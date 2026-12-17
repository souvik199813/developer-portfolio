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

class PortfolioJourneyIT extends BackendFixture {
    @Override protected int phase() { return 17; }

    @Test void loginRefreshAndLogout() throws Exception {
        var user=account(AdminRole.ADMIN);
        var session=login(user.getEmail(),password);
        call(get(AUTH+"/me"),null,session.get("accessToken").asString(),200);
        var rotated=call(post(AUTH+"/refresh"),fields("refreshToken",session.get("refreshToken").asString()),null,200).get("data");
        call(post(AUTH+"/logout"),fields("refreshToken",rotated.get("refreshToken").asString()),null,200);
        call(get(AUTH+"/me"),null,rotated.get("accessToken").asString(),401);
    }

    @Test void inviteRecoverAndSignIn() throws Exception {
        String email="invited@example.test";
        api(post(USERS),fields("email",email,"role","ADMIN","fullName","Invited","password",password),201);
        verify(delivery).sendHtmlEmail(argThat(r -> email.equals(r.recipientEmail())
                && r.htmlContent().contains("/admin/forgot-password")));
        String secret=UUID.randomUUID().toString();
        recover(forgot(email),secret,200);
        login(email,secret);
    }

    @Test void cachedSnapshotEditAndRetirement() throws Exception {
        String id=profile();
        publish(id);
        var redis=db.getBean(org.springframework.data.redis.core.StringRedisTemplate.class);
        String key="portfolio::public-snapshot:v1:"+id+":"+sql.queryForObject(
                "select id from published_snapshots where profile_id=? and is_current",UUID.class,UUID.fromString(id));
        var original=call(get(publicUrl(id)),null,null,200).at("/data/payload");
        assertThat(JSON.readTree(redis.opsForValue().get(key))).isEqualTo(original);
        var body=profileBody();
        body.put("version",1);
        body.put("headline","Second");
        api(put(ADMIN+"profiles/"+id),body,200);
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/payload")).isEqualTo(original);
        publish(id);
        assertThat(redis.hasKey(key)).isFalse();
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/payload/profile/headline").asString()).isEqualTo("Second");
        api(post(publishing(id)+"unpublish"),null,200);
        call(get(publicUrl(id)),null,null,404);
    }

    @Test void visitorMessageAndAdminReply() throws Exception {
        String id=profile();
        createId("website-settings",settings(id));
        publish(id);
        call(post(publicUrl(id)+"/contact"),fields("senderName","Visitor","senderEmail","visitor@example.test",
                "message","Request"),null,201);
        verify(delivery,times(2)).sendHtmlEmail(any());
        String target=ADMIN+"contact-messages/"+sql.queryForObject(
                "select id from contact_messages where profile_id=?",UUID.class,UUID.fromString(id));
        call(post(target+"/reply"),fields("message","Response","version",0),null,401);
        api(post(target+"/reply"),fields("message","Response","version",0),200);
        verify(delivery,times(3)).sendHtmlEmail(any());
        assertThat(api(get(target),null,200).at("/data/status").asString()).isEqualTo("REPLIED");
    }

    @Test void imageAssociationAndRestriction() throws Exception {
        String image=upload("PROFILE_PHOTO").get("id").asString();
        metadata(image,0,"PUBLIC","READY");
        var body=profileBody();
        body.put("profileImageId",image);
        String id=createId("profiles",body);
        publishStatus("profiles",id,0);
        publish(id);
        String url=publicUrl(id)+"/media/"+image;
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        metadata(image,1,"PRIVATE","READY");
        call(get(url),null,null,404);
    }

    @Test void currentResumeDownloadAndReplacement() throws Exception {
        String id=profile();
        String previous=null;
        for(int i=1;i<=2;i++) {
            String doc=upload("RESUME_PDF").get("id").asString();
            metadata(doc,0,"PUBLIC","READY");
            String resume=createId("resumes",fields("profileId",id,"title","Example","versionLabel","v"+i,"documentId",doc));
            publishStatus("resumes",resume,0);
            api(patch(ADMIN+"resumes/"+resume+"/current"),fields("version",1),200);
            assertThat(publish(id).at("/payload/resumes").size()).isOne();
            assertThat(count("select count(*) from resumes where is_current and profile_id=?",UUID.fromString(id))).isOne();
            String url=publicUrl(id)+"/resume/"+doc;
            mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));
            if(previous!=null) call(get(previous),null,null,404);
            previous=url;
        }
    }

    @Test void resetInvalidatesAllActiveSessions() throws Exception {
        var user=account(AdminRole.ADMIN);
        var first=login(user.getEmail(),password);
        var second=login(user.getEmail(),password);
        String replacement=UUID.randomUUID().toString();
        recover(forgot(user.getEmail()),replacement,200);
        for(var session:List.of(first,second)) {
            call(get(AUTH+"/me"),null,session.get("accessToken").asString(),401);
            call(post(AUTH+"/refresh"),fields("refreshToken",session.get("refreshToken").asString()),null,401);
        }
        login(user.getEmail(),replacement);
    }
}
