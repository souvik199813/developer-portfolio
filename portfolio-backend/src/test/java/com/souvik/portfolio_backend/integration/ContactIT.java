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

class ContactIT extends BackendFixture {
    @Override protected int phase() { return 8; }

    private static final String INBOX=ADMIN+"contact-messages";
    private final String address=UUID.randomUUID()+"@example.test";

    private Map<String,Object> message(String from) {
        return fields("senderName","Visitor","senderEmail",from,"message","Private message");
    }

    private String contact() throws Exception {
        String id=profile();
        createId("website-settings",settings(id));
        publish(id);
        return publicUrl(id)+"/contact";
    }

    private String submit() throws Exception {
        var from=UUID.randomUUID()+"@example.test";
        var response=call(post(contact()),message(from),null,201);
        assertThat(response.toString()).doesNotContain(from,"Private message");
        return INBOX+"/"+sql.queryForObject("select id from contact_messages where sender_email=?",UUID.class,from);
    }

    @Test void submissionValidationAndQuotas() throws Exception {
        var id=profile();
        call(post(publicUrl(id)+"/contact"),message(address),null,404);
        publish(id);
        call(post(publicUrl(id)+"/contact"),message(address),null,404);
        String path=contact();
        call(post(path),Map.of(),null,400);
        call(post(path),message("invalid"),null,400);
        var large=message(address);
        large.put("message","a".repeat(5001));
        call(post(path),large,null,400);
        for(int i=0;i<3;i++) call(post(path),message(address),null,201);
        call(post(path),message(address),null,429);
        verify(delivery,times(3)).sendHtmlEmail(argThat(r -> address.equals(r.recipientEmail())
                && r.subject().equals(EmailTemplateType.CONTACT_ACKNOWLEDGEMENT.subject())));
        verify(delivery,times(3)).sendHtmlEmail(argThat(r -> "owner@example.test".equals(r.recipientEmail())
                && address.equals(r.replyToEmail())));
    }

    @Test void managementAndManualRepliedStatus() throws Exception {
        String path=submit();
        clearInvocations(delivery);
        call(get(path),null,null,401);
        api(get(INBOX+"?size=1"),null,200);
        var edit=fields("status","REPLIED","starred",true,"version",0,"replyNotes","External");
        api(patch(path),edit,200);
        api(patch(path),edit,409);
        var saved=api(get(path),null,200).get("data");
        assertThat(saved.get("starred").asBoolean()).isTrue();
        assertThat(saved.get("repliedAt").isNull()).isFalse();
        assertThat(saved.get("replyNotes").asString()).isEqualTo("External");
        verify(delivery,never()).sendHtmlEmail(any());
    }

    @Test void acceptanceCanPrecedeRollbackAndDuplicateOnRetry() throws Exception {
        String path=submit();
        clearInvocations(delivery);
        var reply=fields("message","Answer","version",0);
        transaction().executeWithoutResult(tx -> {
            try { api(post(path+"/reply"),reply,200); } catch(Exception e) { throw new IllegalStateException(e); }
            verify(delivery).sendHtmlEmail(any());
            tx.setRollbackOnly();
        });
        assertThat(api(get(path),null,200).at("/data/version").asLong()).isZero();
        assertThat(api(post(path+"/reply"),reply,200).at("/data/status").asString()).isEqualTo("REPLIED");
        verify(delivery,times(2)).sendHtmlEmail(any());
        api(post(path+"/reply"),reply,409);
    }

    @Test void failedNotificationStillCommitsAndReplyFailurePreservesState() throws Exception {
        when(delivery.sendHtmlEmail(any())).thenThrow(new IllegalStateException("simulated unavailable"));
        String path=submit();
        verify(delivery,times(2)).sendHtmlEmail(any());
        var result=api(post(path+"/reply"),fields("message","Answer","version",0),503);
        assertThat(result.toString()).doesNotContain("simulated unavailable");
        assertThat(api(get(path),null,200).at("/data/version").asLong()).isZero();
    }

    @Test void noSubmissionMailBeforeCommitOrWhenDisabled() throws Exception {
        String path=contact();
        String address=UUID.randomUUID()+"@example.test";
        transaction().executeWithoutResult(tx -> {
            try { call(post(path),message(address),null,201); } catch(Exception e) { throw new IllegalStateException(e); }
            verify(delivery,never()).sendHtmlEmail(any());
            tx.setRollbackOnly();
        });
        assertThat(count("select count(*) from contact_messages where sender_email=?",address))
                .isZero();
        when(delivery.isEnabled()).thenReturn(false);
        submit();
        verify(delivery,never()).sendHtmlEmail(any());
    }
}
