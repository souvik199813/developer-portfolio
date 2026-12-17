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

class SecurityBoundaryIT extends BackendFixture {
    @Override protected int phase() { return 15; }

    @Test void publicAndProtectedRouteMatrix() throws Exception {
        String id=profile();
        publish(id);
        call(get(publicUrl(id)),null,null,200);
        var regular=account(AdminRole.ADMIN);
        String jwt=login(regular.getEmail(),password).get("accessToken").asString();
        for (String path:List.of("profiles","projects","media","contact-messages")) {
            call(get(ADMIN+path),null,null,401);
            call(get(ADMIN+path),null,jwt,200);
        }
        for(String path:List.of(USERS,ADMIN+"super/audit-logs")) {
            call(get(path),null,jwt,403);
            api(get(path),null,200);
        }
        var me=call(get(AUTH+"/me"),null,jwt,200);
        assertThat(me.toString()).doesNotContain("passwordHash","refreshToken","accessToken","failedLoginAttempts");
        sql.update("update admin_users set status='DISABLED' where id=?",regular.getId());
        call(get(AUTH+"/me"),null,jwt,401);
    }

    @Test void statelessHeadersAndCors() throws Exception {
        var result=mvc.perform(get(AUTH+"/me").header("Authorization","Bearer "+bearer))
                .andExpect(status().isOk()).andExpect(header().string("X-Content-Type-Options","nosniff"))
                .andExpect(header().string("X-Frame-Options","DENY"))
                .andExpect(header().doesNotExist("Set-Cookie")).andReturn();
        assertThat(result.getRequest().getSession(false)).isNull();
        String origin="http://localhost:4200";
        mvc.perform(options(ADMIN+"profiles").header("Origin",origin)
                .header("Access-Control-Request-Method","GET"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin",origin))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        mvc.perform(options(ADMIN+"profiles").header("Origin","https://untrusted.example.test")
                .header("Access-Control-Request-Method","GET")).andExpect(status().isForbidden());
        call(get(AUTH+"/me"),null,null,401);
    }

    @Test void denyUnlistedEndpointsAndInspectProductionDefaults() throws Exception {
        for(String path:List.of("/actuator/info","/actuator/env","/swagger-ui/index.html","/v3/api-docs")) {
            call(get(path),null,null,401);
            api(get(path),null,403);
        }
        // Only the security chain is loaded. No Actuator mapping is registered in this fixture.
        mvc.perform(get("/actuator/health")).andExpect(status().isNotFound());
        var production=new org.springframework.core.io.ClassPathResource("application-prod.yml")
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(production.matches("(?s).*api-docs:\\s+enabled: false.*swagger-ui:\\s+enabled: false.*")).isTrue();
        var common=new org.springframework.core.io.ClassPathResource("application.yaml")
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        for(String required:List.of("include-message: never","include-stacktrace: never","show-details: never","include: health,info"))
            assertThat(common.contains(required)).isTrue();
    }

    @Test void credentialDtoAndNotificationLogsAreRedacted() {
        assertThat(new LoginRequest(owner.getEmail(),password).toString().contains(password)).isFalse();
        var log=(ch.qos.logback.classic.Logger)org.slf4j.LoggerFactory.getLogger(EmailNotifications.class);
        var sink=new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>();
        sink.start();
        log.addAppender(sink);
        try {
            when(delivery.sendHtmlEmail(any())).thenThrow(new IllegalStateException(password));
            transaction().executeWithoutResult(tx -> mail.afterCommit(EmailTemplateType.SECURITY_ALERT,
                    owner.getEmail(),"Test",Map.of("name","Test"),null));
            assertThat(sink.list).isNotEmpty();
            assertThat(sink.list.stream().noneMatch(e -> e.getFormattedMessage().contains(password)
                    || e.getFormattedMessage().contains(owner.getEmail()) || e.getThrowableProxy()!=null)).isTrue();
        } finally { log.detachAppender(sink); sink.stop(); }
    }
}
