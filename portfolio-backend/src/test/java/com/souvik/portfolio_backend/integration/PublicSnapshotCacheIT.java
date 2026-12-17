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

class PublicSnapshotCacheIT extends BackendFixture {
    @Override protected int phase() { return 7; }

    private org.springframework.data.redis.core.StringRedisTemplate redis;
    @BeforeEach void connect() {
        redis=db.getBean(org.springframework.data.redis.core.StringRedisTemplate.class);
        try(var connection=redis.getConnectionFactory().getConnection()) {
            assertThat(connection.ping()).isEqualTo("PONG");
        }
    }

    private String key(String id) {
        return "portfolio::public-snapshot:v1:"+id+":"+sql.queryForObject(
                "select id from published_snapshots where profile_id=? and is_current",UUID.class,UUID.fromString(id));
    }

    @Test void missStoreHitExpiryAndRepopulation() throws Exception {
        String id=profile();
        publish(id);
        String key=key(id);
        assertThat(redis.hasKey(key)).isFalse();
        var original=call(get(publicUrl(id)),null,null,200).at("/data/payload");
        assertThat(JSON.readTree(redis.opsForValue().get(key))).isEqualTo(original);
        assertThat(redis.getExpire(key,TimeUnit.MILLISECONDS)).isBetween(1L,5000L);
        redis.opsForValue().set(key,"{\"profile\":{\"headline\":\"cached\"}}",Duration.ofSeconds(2));
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/payload/profile/headline").asString()).isEqualTo("cached");
        redis.expire(key,Duration.ofMillis(50));
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(3);
        while(redis.hasKey(key) && System.nanoTime()<end) Thread.sleep(20);
        assertThat(redis.hasKey(key)).isFalse();
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/payload")).isEqualTo(original);
        assertThat(redis.hasKey(key)).isTrue();
    }

    @Test void corruptAndOversizedValuesFallBackToPostgres() throws Exception {
        String id=profile();
        var data=publish(id).get("payload");
        for(String invalid:List.of("{","{}","x".repeat(524289))) {
            redis.opsForValue().set(key(id),invalid);
            assertThat(call(get(publicUrl(id)),null,null,200).at("/data/payload")).isEqualTo(data);
            assertThat(JSON.readTree(redis.opsForValue().get(key(id)))).isEqualTo(data);
        }
    }

    @Test void retirementAndRollbackRespectDatabasePointer() throws Exception {
        String id=profile();
        publish(id);
        assertThat(race(() -> call(get(publicUrl(id)),null,null,200).at("/data/revision").asInt())).containsExactly(1,1);
        String old=key(id), raw=redis.opsForValue().get(old);
        transaction().executeWithoutResult(tx -> {
            try { publish(id); } catch(Exception e) { throw new IllegalStateException(e); }
            tx.setRollbackOnly();
        });
        assertThat(redis.hasKey(old)).isTrue();
        publish(id);
        assertThat(redis.hasKey(old)).isFalse();
        redis.opsForValue().set(old,raw,Duration.ofSeconds(10));
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/revision").asLong()).isEqualTo(2);
        String current=key(id);
        api(post(publishing(id)+"unpublish"),null,200);
        assertThat(redis.hasKey(current)).isFalse();
        call(get(publicUrl(id)),null,null,404);
    }

    @Test void unavailableCacheAndRecovery() throws Exception {
        String id=profile();
        publish(id);
        var broken=mock(org.springframework.data.redis.core.StringRedisTemplate.class);
        when(broken.opsForValue()).thenThrow(new org.springframework.data.redis.RedisConnectionFailureException("fixture"));
        var fallback = new PublicSnapshotCacheService(
                org.springframework.orm.jpa.SharedEntityManagerCreator.createSharedEntityManager(db.getBean(jakarta.persistence.EntityManagerFactory.class)),
                db.getBean(PublishedSnapshotRepository.class),broken,true,5);
        var result=transaction().execute(tx -> fallback.current(UUID.fromString(id)));
        assertThat(result.revision()).isOne();
        assertThat(redis.hasKey(key(id))).isFalse();
        call(get(publicUrl(id)),null,null,200);
        assertThat(redis.hasKey(key(id))).isTrue();
    }
}
