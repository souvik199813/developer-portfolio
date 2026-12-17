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

class PublishingIT extends BackendFixture {
    @Override protected int phase() { return 6; }

    @Test void publicProjectionAndRepublishing() throws Exception {
        String id=profile(), url=publicUrl(id);
        call(get(url),null,null,404);
        createId("website-settings",settings(id));
        createId("projects",fields("profileId",id,"slug","draft","title","Hidden","category","web",
                "shortDescription","Demo","featured",true,"displayOrder",1));
        var first=publish(id);
        assertThat(first.get("revision").asLong()).isOne();
        assertThat(first.at("/payload/projects").size()).isZero();
        assertThat(first.toString()).doesNotContain("private@example.test","contactEmail","publishingNotes","Hidden");
        var current=api(get(publishing(id)+"current"),null,200).at("/data/payload");
        assertThat(current).isEqualTo(first.get("payload"));
        call(get(url+"/sections/unknown"),null,null,404);
        var replacement=profileBody();
        replacement.put("headline","After");
        replacement.put("version",1);
        api(put(ADMIN+"profiles/"+id),replacement,200);
        assertThat(call(get(url+"/sections/profile"),null,null,200).at("/data/headline").asString()).isEqualTo("Before");
        assertThat(publish(id).get("revision").asLong()).isEqualTo(2);
        assertThat(call(get(url),null,null,200).at("/data/payload/profile/headline").asString()).isEqualTo("After");
        assertThat(count("select count(*) from audit_logs where action='PUBLISH' and entity_id=?",UUID.fromString(id))).isEqualTo(2);
        api(post(publishing(id)+"unpublish"),null,200);
        call(get(url),null,null,404);
        api(get(publishing(id)+"current"),null,404);
    }

    @Test void rollbackPreservesPreviousRevision() throws Exception {
        String id=profile();
        publish(id);
        assertThatThrownBy(() -> transaction().executeWithoutResult(tx -> {
            try { publish(id); } catch(Exception e) { throw new IllegalStateException(e); }
            sql.queryForObject("select 1/0",Integer.class);
        })).isInstanceOf(org.springframework.dao.DataAccessException.class);
        assertThat(count("select count(*) from published_snapshots where profile_id=?",UUID.fromString(id))).isOne();
        assertThat(call(get(publicUrl(id)),null,null,200).at("/data/revision").asLong()).isOne();
    }

    @Test void simultaneousPublicationSerializesRevisions() throws Exception {
        String id=profile();
        assertThat(race(() -> publish(id).get("revision").asInt())).containsExactlyInAnyOrder(1,2);
        assertThat(count("select count(*) from published_snapshots where profile_id=? and is_current",UUID.fromString(id))).isOne();
        assertThat(count("select count(*) from published_snapshots where profile_id=? and payload->'profile'->>'id'=?",
                UUID.fromString(id),id)).isEqualTo(2);
    }
}
