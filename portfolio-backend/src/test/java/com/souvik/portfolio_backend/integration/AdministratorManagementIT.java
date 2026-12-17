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

class AdministratorManagementIT extends BackendFixture {
    @Override protected int phase() { return 4; }

    private Map<String,Object> create(String email) {
        return Map.of("email", email, "password", password, "role","ADMIN", "fullName"," Test Admin ");
    }

    @Test void listAndAuthorize() throws Exception {
        call(get(USERS), null, null, 401);
        String regular = login(account(AdminRole.ADMIN).getEmail(), password).get("accessToken").asString();
        call(get(USERS), null, regular, 403);
        call(post(USERS), create("forbidden@example.test"), regular, 403);
        var first = api(get(USERS + "?size=1"), null, 200).at("/data/content");
        assertThat(first.size()).isOne();
        var second = api(get(USERS + "?page=1&size=1"), null, 200).at("/data/content/0/id");
        assertThat(first.at("/0/id").asString()).isLessThan(second.asString());
        api(get(USERS + "?size=101"), null, 400);
    }

    @Test void createNormalizeAuditAndRejectDuplicates() throws Exception {
        var response = api(post(USERS),create("Test@Example.test"),201).get("data");
        var saved = users.findByEmail("test@example.test").orElseThrow();
        assertThat(encoder.matches(password,saved.getPasswordHash())).isTrue();
        assertThat(response.propertyNames()).containsOnly("id","fullName","email","role","status","lastLoginAt","version");
        assertThat(response.get("fullName").asString()).isEqualTo("Test Admin");
        assertThat(saved.getStatus()).isEqualTo(AdminStatus.ACTIVE);
        verify(delivery).sendHtmlEmail(argThat(r -> r.recipientEmail().equals(saved.getEmail())
                && r.subject().equals(EmailTemplateType.ADMINISTRATOR_INVITATION.subject())));
        api(post(USERS),create("test@example.test"),409);
        assertThat(count("select count(*) from audit_logs where entity_id=? and action='CREATE'",saved.getId())).isOne();
    }

    @Test void rejectInvalidFieldsAndRollBackInvitation() throws Exception {
        api(post(USERS), Map.of(),400);
        api(post(USERS),create("invalid"),400);
        doThrow(new IllegalStateException("fixture")).when(mail).forgotUrl();
        assertThatThrownBy(() -> api(post(USERS),create("rollback@example.test"),201))
                .hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(users.existsByEmail("rollback@example.test")).isFalse();
        verify(delivery,never()).sendHtmlEmail(any());
    }

    @Test void changeAccessRevokesTokensAndGuardsVersion() throws Exception {
        var user = account(AdminRole.ADMIN);
        var session = login(user.getEmail(), password);
        call(post(AUTH + "/forgot-password"), Map.of("email",user.getEmail()),null,200);
        String url = USERS + "/" + user.getId() + "/access";
        long v = users.findById(user.getId()).orElseThrow().getVersion();
        var change = Map.of("version",v,"role","SUPER_ADMIN","status","INACTIVE");
        api(patch(USERS + "/" + owner.getId() + "/access"),change,400);
        var changed = api(patch(url),change,200).get("data");
        assertThat(changed.get("role").asString()).isEqualTo("SUPER_ADMIN");
        api(patch(url),change,409);
        call(get(AUTH + "/me"),null,session.get("accessToken").asString(),401);
        assertThat(count("select count(*) from password_reset_tokens where admin_user_id=? and revoked_at is not null",user.getId())).isOne();
        assertThat(count("select count(*) from refresh_tokens where admin_user_id=? and revoked_at is not null",user.getId())).isOne();
        api(patch(url),Map.of("version",v+1,"role","ADMIN","status","DISABLED"),200);
        assertThat(users.findById(user.getId()).orElseThrow().getStatus()).isEqualTo(AdminStatus.DISABLED);
    }
}
