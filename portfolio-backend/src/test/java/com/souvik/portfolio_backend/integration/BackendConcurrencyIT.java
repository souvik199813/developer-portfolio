package com.souvik.portfolio_backend.integration;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.service.*;
import com.souvik.portfolio_backend.service.impl.*;
import com.souvik.portfolio_backend.support.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;

class BackendConcurrencyIT extends BackendFixture {
    @Override protected int phase() { return 16; }

    @Test @Timeout(60) void concurrentAdminContentAndMediaEdits() throws Exception {
        var user=account(AdminRole.ADMIN);
        var change=fields("version",0,"role","ADMIN","status","DISABLED");
        assertThat(race(() -> edit("PATCH",USERS+"/"+user.getId()+"/access",change))).containsExactlyInAnyOrder(200,409);
        String id=profile();
        var input=profileBody();
        input.put("version",1);
        assertThat(race(() -> edit("PUT",ADMIN+"profiles/"+id,input))).containsExactlyInAnyOrder(200,409);
        String media=upload("PROJECT_IMAGE").get("id").asString();
        assertThat(race(() -> edit("PATCH",ADMIN+"media/"+media,
                fields("version",0,"visibility","PUBLIC","status","READY")))).containsExactlyInAnyOrder(200,409);
    }

    private int edit(String method,String url,Object body) throws Exception {
        return mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method),url)
                .header("Authorization","Bearer "+bearer).contentType("application/json")
                .content(JSON.writeValueAsBytes(body))).andReturn().getResponse().getStatus();
    }

    @Test @Timeout(60) void duplicateAndPublishingRaces() throws Exception {
        var body=profileBody();
        assertThat(race(() -> concurrentStatus(ADMIN+"profiles",body,bearer))).containsExactlyInAnyOrder(201,409);
        String id=profile();
        assertThat(race(() -> publish(id).get("revision").asInt())).containsExactlyInAnyOrder(1,2);
        assertThat(count("select count(*) from published_snapshots where is_current and profile_id=?",UUID.fromString(id))).isOne();
    }

    @Test @Timeout(60) void simultaneousRefreshAndRecoveryConsumption() throws Exception {
        var user=account(AdminRole.ADMIN);
        var session=login(user.getEmail(),password);
        var refresh=Map.of("refreshToken",session.get("refreshToken").asString());
        assertThat(race(() -> concurrentStatus(AUTH+"/refresh",refresh,null))).containsExactlyInAnyOrder(200,401);
        sql.update("insert into email_rate_limits values ('expired-fixture',1,2,1)");
        var forgot=Map.of("email",user.getEmail());
        assertThat(race(() -> concurrentStatus(AUTH+"/forgot-password",forgot,null))).containsExactly(200,200);
        assertThat(count("select count(*) from email_rate_limits where bucket='expired-fixture'")).isZero();
        assertThat(count("select count(*) from password_reset_tokens where admin_user_id=?",user.getId())).isOne();
        var code=org.mockito.ArgumentCaptor.forClass(String.class);
        verify(mail).resetUrl(code.capture());
        var reset=fields("token",code.getValue(),"newPassword",UUID.randomUUID().toString());
        assertThat(race(() -> concurrentStatus(AUTH+"/reset-password",reset,null))).containsExactlyInAnyOrder(200,400);
    }

    private void measure(String scenario,Callable<?> action) throws Exception {
        var stats=db.getBean(jakarta.persistence.EntityManagerFactory.class)
                .unwrap(org.hibernate.SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);
        var pool=db.getBean(com.zaxxer.hikari.HikariDataSource.class).getHikariPoolMXBean();
        long before=stats.getPrepareStatementCount();
        double[] elapsed=new double[8];
        int active=0;
        for(int i=0;i<elapsed.length;i++) {
            long start=System.nanoTime();
            action.call();
            elapsed[i]=(System.nanoTime()-start)/1e6;
            active=Math.max(active,pool.getActiveConnections());
        }
        Arrays.sort(elapsed);
        System.out.printf(Locale.ROOT,
                "METRIC %s n=8 mean=%.3f min=%.3f max=%.3f p50=%.3f p95=%.3f statements=%d activeAfter=%d pool=%d errors=0%n",
                scenario,Arrays.stream(elapsed).average().orElseThrow(),elapsed[0],elapsed[7],elapsed[3],elapsed[7],
                stats.getPrepareStatementCount()-before,active,pool.getTotalConnections());
    }

    @Test @Timeout(60) void boundedReadAndWriteTimings() throws Exception {
        String id=profile();
        publish(id);
        var redis=db.getBean(org.springframework.data.redis.core.StringRedisTemplate.class);
        String key="portfolio::public-snapshot:v1:"+id+":"+sql.queryForObject(
                "select id from published_snapshots where profile_id=? and is_current",UUID.class,UUID.fromString(id));
        Callable<JsonNode> read=() -> call(get(publicUrl(id)),null,null,200);
        measure("miss",() -> {
            redis.delete(key);
            var response=read.call();
            assertThat(redis.hasKey(key)).isTrue();
            return response;
        });
        measure("hit",() -> {
            assertThat(redis.hasKey(key)).isTrue();
            return read.call();
        });
        measure("pagination",() -> api(get(ADMIN+"profiles?size=5"),null,200));
        measure("publication",() -> publish(id));
        var file=new org.springframework.mock.web.MockMultipartFile("file","fixture.png","image/png",document(false));
        var validator=new MediaFileValidator();
        measure("image",() -> validator.validate(file,MediaPurpose.PROFILE_PHOTO));
    }

    @Test @Timeout(60) void fallbackTransactionAndProviderTimings() throws Exception {
        UUID id=UUID.fromString(profile());
        publish(id.toString());
        var broken=mock(org.springframework.data.redis.core.StringRedisTemplate.class);
        when(broken.opsForValue()).thenThrow(new org.springframework.data.redis.RedisConnectionFailureException("fixture"));
        var em=org.springframework.orm.jpa.SharedEntityManagerCreator.createSharedEntityManager(
                db.getBean(jakarta.persistence.EntityManagerFactory.class));
        var service=new PublicSnapshotCacheService(em,db.getBean(PublishedSnapshotRepository.class),broken,true,5);
        measure("fallback",() -> transaction().execute(tx -> service.current(id)));
        measure("rollback",() -> transaction().execute(tx -> {
            tx.setRollbackOnly();
            return users.findById(owner.getId()).orElseThrow();
        }));
        when(delivery.sendHtmlEmail(any())).thenAnswer(inv -> { Thread.sleep(10); return "accepted"; });
        measure("provider10ms",() -> mail.send(EmailTemplateType.SECURITY_ALERT,owner.getEmail(),
                "Fixture",Map.of("name","Fixture"),null));
    }
}
