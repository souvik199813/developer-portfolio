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

class ContentApiIT extends BackendFixture {
    @Override protected int phase() { return 5; }

    private static final Set<String> PUBLISHABLE = Set.of("profiles", "skill-groups", "skills", "experiences", "projects", "education", "certifications", "achievements", "blog-posts", "resumes");
    private static final Set<String> UNIQUE = Set.of("profiles", "profile-languages", "social-links", "skill-groups", "experiences", "projects", "project-technologies", "project-media", "education", "certifications", "achievements", "blog-posts", "blog-tags", "resumes", "website-settings");

    private String parent(String kind, String p) throws Exception {
        return createId(kind,request(kind,p));
    }

    private Map<String,Object> request(String kind,String p) throws Exception {
        return switch (kind) {
            case "profiles" -> profileBody();
            case "profile-languages" -> fields("profileId",p,"languageName","English","languageCode","en","proficiency","NATIVE","displayOrder",1,"isVisible",true);
            case "social-links" -> fields("profileId",p,"platform","site","label","Site","url","https://example.test","displayOrder",1,"isVisible",true);
            case "skill-groups" -> fields("profileId",p,"name","Data","category","storage","slug","data","displayOrder",1);
            case "skills" -> fields("skillGroupId",parent("skill-groups",p),"name","SQL","featured",false,"displayOrder",1);
            case "experiences" -> fields("profileId",p,"slug","work","companyName","Example","jobTitle","Engineer","isCurrent",true,"displayOrder",1);
            case "experience-responsibilities" -> fields("experienceId",parent("experiences",p),"responsibility","Design","displayOrder",1);
            case "experience-achievements" -> fields("experienceId",parent("experiences",p),"achievement","Delivery","displayOrder",1);
            case "experience-technologies" -> fields("experienceId",parent("experiences",p),"technologyName","SQL","displayOrder",1);
            case "projects" -> fields("profileId",p,"slug","app","title","App","category","web","shortDescription","Sample","featured",true,"displayOrder",1);
            case "project-contributions" -> fields("projectId",parent("projects",p),"contribution","Design","displayOrder",1);
            case "project-technologies" -> fields("projectId",parent("projects",p),"technologyName","Java","displayOrder",1);
            case "project-media" -> fields("projectId",parent("projects",p),"mediaAssetId",upload("PROJECT_IMAGE").get("id").asString(),"displayOrder",1);
            case "education" -> fields("profileId",p,"slug","edu","qualification","BS","institution","Example","displayOrder",1);
            case "certifications" -> fields("profileId",p,"slug","cert","title","Test","issuer","Example","featured",true,"displayOrder",1);
            case "achievements" -> fields("profileId",p,"slug","award","title","Test","featured",true,"displayOrder",1);
            case "blog-posts" -> fields("profileId",p,"slug","post","title","Post","category","web","bodyMarkdown","Content","featured",true,"displayOrder",1);
            case "blog-tags" -> fields("blogPostId",parent("blog-posts",p),"tagName","Test","tagSlug","test","displayOrder",1);
            case "resumes" -> fields("profileId",p,"title","Test","versionLabel","v1","documentId",upload("RESUME_PDF").get("id").asString());
            case "website-settings" -> settings(p);
            default -> throw new IllegalArgumentException(kind);
        };
    }

    private void lifecycle(String kind) throws Exception {
        String base = ADMIN + kind;
        call(get(base),null,null,401);
        api(post(base),Map.of(),400);
        api(get(base+"/invalid"),null,400);
        api(get(base+"/"+UUID.randomUUID()),null,404);
        api(get(base+"?size=0"),null,400);
        var body = request(kind,kind.equals("profiles") ? null : profile());
        var id = createId(kind,body);
        String target = base+"/"+id;
        if (UNIQUE.contains(kind)) api(post(base),body,409);
        var saved = api(get(target),null,200).get("data");
        assertThat(saved.get("version").asLong()).isZero();
        var page = api(get(base+"?size=2"),null,200).at("/data/content");
        assertThat(page.size()).isBetween(1,2);
        if (page.size()==2) assertThat(page.at("/0/id").asString()).isLessThan(page.at("/1/id").asString());
        assertThat(api(get(base+"?size=2"),null,200).at("/data/content")).isEqualTo(page);
        for (var key : body.keySet()) {
            if (!key.endsWith("Id")) continue;
            assertThat(saved.get(key).asString()).isEqualTo(body.get(key));
            var invalid = new HashMap<>(body);
            invalid.put(key,UUID.randomUUID());
            api(post(base),invalid,404);
        }
        String field = switch(kind) {
            case "profiles" -> "headline";
            case "resumes" -> "title";
            case "website-settings" -> "tagline";
            default -> "displayOrder";
        };
        body.put(field,field.equals("displayOrder") ? 2 : "Edited");
        body.put("version",0);
        var updated = api(put(target),body,200).get("data");
        assertThat(updated.get("version").asLong()).isOne();
        api(put(target),body,409);
        assertThat(api(get(target),null,200).at("/data/"+field).asString()).isEqualTo(body.get(field).toString());
        assertThat(count("select count(*) from audit_logs where entity_id=?",UUID.fromString(id))).isEqualTo(2);
        long version=1;
        if (PUBLISHABLE.contains(kind)) {
            var published = publishStatus(kind,id,version++);
            assertThat(published.get("status").asString()).isEqualTo("PUBLISHED");
        }
        if (!kind.equals("profiles")) {
            api(delete(target+"?version=0"),null,409);
            api(delete(target+"?version="+version),null,200);
            api(get(target),null,404);
            assertThat(count("select count(*) from audit_logs where entity_id=? and action='DELETE'",UUID.fromString(id))).isOne();
        }
    }

    @Test void profilesLifecycle() throws Exception { lifecycle("profiles"); }
    @Test void profileLanguagesLifecycle() throws Exception { lifecycle("profile-languages"); }
    @Test void socialLinksLifecycle() throws Exception { lifecycle("social-links"); }
    @Test void skillGroupsLifecycle() throws Exception { lifecycle("skill-groups"); }
    @Test void skillsLifecycle() throws Exception { lifecycle("skills"); }
    @Test void experiencesLifecycle() throws Exception { lifecycle("experiences"); }
    @Test void experienceResponsibilitiesLifecycle() throws Exception { lifecycle("experience-responsibilities"); }
    @Test void experienceAchievementsLifecycle() throws Exception { lifecycle("experience-achievements"); }
    @Test void experienceTechnologiesLifecycle() throws Exception { lifecycle("experience-technologies"); }
    @Test void projectsLifecycle() throws Exception { lifecycle("projects"); }
    @Test void projectContributionsLifecycle() throws Exception { lifecycle("project-contributions"); }
    @Test void projectTechnologiesLifecycle() throws Exception { lifecycle("project-technologies"); }
    @Test void projectMediaLifecycle() throws Exception { lifecycle("project-media"); }
    @Test void educationLifecycle() throws Exception { lifecycle("education"); }
    @Test void certificationsLifecycle() throws Exception { lifecycle("certifications"); }
    @Test void achievementsLifecycle() throws Exception { lifecycle("achievements"); }
    @Test void blogPostsLifecycle() throws Exception { lifecycle("blog-posts"); }
    @Test void blogTagsLifecycle() throws Exception { lifecycle("blog-tags"); }
    @Test void resumesLifecycle() throws Exception { lifecycle("resumes"); }
    @Test void websiteSettingsLifecycle() throws Exception { lifecycle("website-settings"); }

    @Test void rejectsDateAndUrlViolations() throws Exception {
        String p=profile();
        var cert=request("certifications",p);
        cert.put("issuedOn","2025-02-01");
        cert.put("expiresOn","2025-01-01");
        api(post(ADMIN+"certifications"),cert,400);
        var project=request("projects",p);
        project.put("demoUrl","http://example.test");
        api(post(ADMIN+"projects"),project,400);
        project.remove("demoUrl");
        project.put("startDate","2026-01-01");
        project.put("endDate","2025-01-01");
        api(post(ADMIN+"projects"),project,400);
    }

    @Test void metadataAndAudit() throws Exception {
        var id=upload("PROJECT_IMAGE").get("id").asString();
        metadata(id,0,"PUBLIC","READY");
        api(get(ADMIN+"media?size=1"),null,200);
        assertThat(api(get(ADMIN+"media/"+id),null,200).at("/data/altText").asString()).isEqualTo("edited");
        assertThat(api(get(ADMIN+"super/audit-logs?size=1"),null,200).at("/data/content").size()).isOne();
    }

    @Test void analyticsRequirePublicationAndAggregate() throws Exception {
        String p=profile(), url=publicUrl(p)+"/analytics";
        call(post(url),Map.of("path","/"),null,404);
        publish(p);
        call(post(url),Map.of("path","/invalid"),null,400);
        for(int i=0;i<2;i++) call(post(url),Map.of("path","/about"),null,200);
        var today=LocalDate.now(ZoneOffset.UTC);
        String report=ADMIN+"analytics/"+p+"?from="+today+"&to="+today;
        call(get(report),null,null,401);
        assertThat(api(get(report),null,200).at("/data/0/eventCount").asLong()).isEqualTo(2);
    }
}
