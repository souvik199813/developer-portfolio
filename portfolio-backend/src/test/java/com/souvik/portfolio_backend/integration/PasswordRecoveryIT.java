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

class PasswordRecoveryIT extends BackendFixture {
    @Override protected int phase() { return 10; }

    private final String replacement = UUID.randomUUID().toString();

    @BeforeEach void freshWindows() { sql.update("delete from email_rate_limits"); }

    @Test void genericResponsesAndNoDeliveryForIneligibleAccounts() throws Exception {
        var normal=account(AdminRole.ADMIN);
        var eligible=call(post(AUTH+"/forgot-password"),Map.of("email",normal.getEmail()),null,200);
        clearInvocations(delivery);
        var addresses=new ArrayList<String>();
        addresses.add("unknown@example.test");
        for(var state : List.of(AdminStatus.INACTIVE,AdminStatus.DISABLED)) {
            var user=account(AdminRole.ADMIN);
            user.setStatus(state);
            users.saveAndFlush(user);
            addresses.add(user.getEmail());
        }
        for(var email:addresses) {
            var response=call(post(AUTH+"/forgot-password"),Map.of("email",email),null,200);
            assertThat(response.get("message")).isEqualTo(eligible.get("message"));
            assertThat(response.toString()).doesNotContain(email);
        }
        verify(delivery,never()).sendHtmlEmail(any());
    }

    @Test void digestExpiryRevocationAndWindowCleanup() throws Exception {
        var user=account(AdminRole.ADMIN);
        String first=forgot(user.getEmail().toUpperCase(Locale.ROOT));
        String digest=com.souvik.portfolio_backend.security.TokenSecrets.hash(first);
        assertThat(count("select count(*) from password_reset_tokens where token_hash=? and admin_user_id=? and expires_at between now()+interval '13 min' and now()+interval '16 min'",digest,user.getId())).isOne();
        call(post(AUTH+"/forgot-password"),Map.of("email",user.getEmail()),null,200);
        assertThat(count("select count(*) from password_reset_tokens where admin_user_id=?",user.getId())).isOne();
        sql.update("update email_rate_limits set window_start=1, expires_epoch=901 where bucket like 'forgot-email-%'");
        String next=forgot(user.getEmail());
        assertThat(count("select count(*) from email_rate_limits where window_start=1")).isZero();
        recover(first,replacement,400);
        sql.update("update password_reset_tokens set created_at=now()-interval '1 hour', expires_at=now()-interval '1 minute' where admin_user_id=?",user.getId());
        recover(next,replacement,400);
        recover("a".repeat(43),replacement,400);
        recover("short",replacement,400);
    }

    @Test void byteBoundarySingleUseAndSessionInvalidation() throws Exception {
        var user=account(AdminRole.ADMIN);
        var session=login(user.getEmail(),password);
        String code=forgot(user.getEmail());
        String boundary="\u00e9".repeat(36);
        recover(code,boundary+"a",400);
        recover(code,"short",400);
        recover(code,boundary,200);
        recover(code,boundary,400);
        call(get(AUTH+"/me"),null,session.get("accessToken").asString(),401);
        call(post(AUTH+"/refresh"),Map.of("refreshToken",session.get("refreshToken").asString()),null,401);
        call(post(AUTH+"/login"),Map.of("email",user.getEmail(),"password",password),null,401);
        login(user.getEmail(),boundary);
        verify(delivery).sendHtmlEmail(argThat(r -> r.subject().equals(EmailTemplateType.PASSWORD_RESET_SUCCESS.subject())));
    }

    @Test void rollbackAndConcurrentSingleUse() throws Exception {
        var user=account(AdminRole.ADMIN);
        String code=forgot(user.getEmail());
        transaction().executeWithoutResult(tx -> {
            try { recover(code,replacement,200); } catch(Exception e) { throw new IllegalStateException(e); }
            tx.setRollbackOnly();
        });
        login(user.getEmail(),password);
        var body=fields("token",code,"newPassword",replacement);
        assertThat(race(() -> concurrentStatus(AUTH+"/reset-password",body,null))).containsExactlyInAnyOrder(200,400);
        login(user.getEmail(),replacement);
    }

    @Test void globalQuotaAndPostCommitDeliveryFailure() throws Exception {
        var user=account(AdminRole.ADMIN);
        when(delivery.sendHtmlEmail(any())).thenThrow(new IllegalStateException("mock outage"));
        forgot(user.getEmail());
        assertThat(count("select count(*) from password_reset_tokens where admin_user_id=?",user.getId())).isOne();
        sql.update("update email_rate_limits set requests=20 where bucket='forgot-global-hour'");
        var other=account(AdminRole.ADMIN);
        call(post(AUTH+"/forgot-password"),Map.of("email",other.getEmail()),null,200);
        assertThat(count("select count(*) from password_reset_tokens where admin_user_id=?",other.getId())).isZero();
    }

    @Test void lockoutAlertsButExistingSessionRemainsActive() throws Exception {
        var user=account(AdminRole.ADMIN);
        var session=login(user.getEmail(),password);
        sql.update("update admin_users set failed_login_attempts=4 where id=?",user.getId());
        call(post(AUTH+"/login"),fields("email",user.getEmail(),"password",replacement),null,401);
        verify(delivery).sendHtmlEmail(argThat(r -> r.subject().equals(EmailTemplateType.SECURITY_ALERT.subject())));
        call(post(AUTH+"/login"),fields("email",user.getEmail(),"password",password),null,401);
        call(get(AUTH+"/me"),null,session.get("accessToken").asString(),200);
        call(post(AUTH+"/refresh"),Map.of("refreshToken",session.get("refreshToken").asString()),null,200);
    }
}
