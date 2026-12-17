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
import java.nio.file.Files;

class MediaApiIT extends BackendFixture {
    @Override protected int phase() { return 11; }

    private MediaAsset asset(String id) {
        return db.getBean(MediaAssetRepository.class).findById(UUID.fromString(id)).orElseThrow();
    }

    @Test void uploadMetadataAndAuthenticatedDownloads() throws Exception {
        for (var purpose : MediaPurpose.values()) {
            var created=upload(purpose.name());
            boolean pdf=purpose.name().endsWith("PDF");
            String id=created.get("id").asString();
            var row=asset(id);
            assertThat(row.getVisibility()).isEqualTo(MediaVisibility.PRIVATE);
            assertThat(row.getStorageKey()).matches("[a-f0-9-]{36}[.](png|pdf)");
            assertThat(row.getOriginalFileName()).isEqualTo(pdf?"sample.pdf":"sample.png");
            assertThat(row.getAltText()).isEqualTo("example");
            assertThat(created.toString()).doesNotContain("storageKey","storageNamespace","uploadedBy");
            var bytes=Files.readAllBytes(directory.resolve(row.getStorageKey()));
            assertThat(bytes.length).isEqualTo(row.getFileSizeBytes());
            assertThat(row.getChecksumSha256()).isEqualTo(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes)));
            if(!pdf) {
                assertThat(row.getWidth()).isEqualTo(16);
                assertThat(row.getHeight()).isEqualTo(12);
            }
            String url=ADMIN+"media/"+id+"/file";
            call(get(url),null,null,401);
            mvc.perform(get(url).header("Authorization","Bearer "+bearer))
                    .andExpect(status().isOk()).andExpect(content().bytes(bytes))
                    .andExpect(content().contentType(pdf?"application/pdf":"image/png"))
                    .andExpect(header().string("X-Content-Type-Options","nosniff"))
                    .andExpect(header().string("Content-Disposition",org.hamcrest.Matchers.startsWith(pdf?"attachment":"inline")));
        }
    }

    @Test void publishedReferenceBecomesUnavailableAfterArchive() throws Exception {
        String id=upload("PROFILE_PHOTO").get("id").asString();
        metadata(id,0,"PUBLIC","READY");
        var body=profileBody();
        body.put("profileImageId",id);
        String p=createId("profiles",body), url=publicUrl(p)+"/media/"+id;
        publishStatus("profiles",p,0);
        call(get(url),null,null,404);
        publish(p);
        mvc.perform(get(url)).andExpect(status().isOk());
        metadata(id,1,"PRIVATE","READY");
        call(get(url),null,null,404);
        metadata(id,2,"PRIVATE","ARCHIVED");
        api(get(ADMIN+"media/"+id+"/file"),null,404);
        api(delete(ADMIN+"media/"+id+"?version=3"),null,409);
        assertThat(call(get(publicUrl(p)),null,null,200).at("/data/payload/profile/profileImageId").asString()).isEqualTo(id);
        call(get(url),null,null,404);
        String replacement=upload("PROFILE_PHOTO").get("id").asString();
        metadata(replacement,0,"PUBLIC","READY");
        body.put("profileImageId",replacement);
        body.put("version",1);
        api(put(ADMIN+"profiles/"+p),body,200);
        assertThat(publish(p).at("/payload/profile/profileImageId").asString()).isEqualTo(replacement);
    }

    @Test void missingAndDamagedFilesAreUnavailable() throws Exception {
        String id=upload("PROJECT_IMAGE").get("id").asString();
        var path=directory.resolve(asset(id).getStorageKey());
        Files.write(path,new byte[]{1});
        api(get(ADMIN+"media/"+id+"/file"),null,503);
        Files.delete(path);
        api(get(ADMIN+"media/"+id+"/file"),null,503);
        api(get(ADMIN+"media/"+UUID.randomUUID()+"/file"),null,404);
    }

    @Test void purgeCanLoseObjectBeforeCommit() throws Exception {
        String id=upload("CERTIFICATE_IMAGE").get("id").asString();
        var path=directory.resolve(asset(id).getStorageKey());
        metadata(id,0,"PRIVATE","ARCHIVED");
        String url=ADMIN+"media/"+id;
        api(delete(url+"?version=0"),null,409);
        transaction().executeWithoutResult(tx -> {
            try { api(delete(url+"?version=1"),null,200); } catch(Exception e) { throw new IllegalStateException(e); }
            tx.setRollbackOnly();
        });
        assertThat(asset(id).getStatus()).isEqualTo(MediaStatus.ARCHIVED);
        assertThat(path).doesNotExist();
        api(delete(url+"?version=1"),null,200);
        api(get(url),null,404);
    }

    @Test void rollbackCleansUploadsUnlessCompensationFails() {
        for(boolean fail: List.of(false,true)) {
            var path=transaction().execute(tx -> {
                try {
                    String id=upload("PROFILE_PHOTO").get("id").asString();
                    var object=directory.resolve(asset(id).getStorageKey());
                    assertThat(object).isRegularFile();
                    if(fail) {
                        Files.delete(object);
                        Files.createDirectory(object);
                        Files.createFile(object.resolve("block"));
                    }
                    tx.setRollbackOnly();
                    return object;
                } catch(Exception e) { throw new IllegalStateException(e); }
            });
            assertThat(count("select count(*) from media_assets where storage_key=?",path.getFileName().toString())).isZero();
            assertThat(Files.exists(path)).isEqualTo(fail);
        }
    }
}
