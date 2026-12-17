package com.souvik.portfolio_backend.service;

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
import org.springframework.mock.web.MockMultipartFile;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.apache.pdfbox.pdmodel.*;

class MediaDocumentUnitTest {

    private final MediaFileValidator validator=new MediaFileValidator();

    private MockMultipartFile file(String name,byte[] bytes) {
        return new MockMultipartFile("file",name,"application/octet-stream",bytes);
    }

    private byte[] image(int w,int h,String format) throws Exception {
        var out=new java.io.ByteArrayOutputStream();
        assertThat(javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(w,h,
                java.awt.image.BufferedImage.TYPE_BYTE_GRAY),format,out)).isTrue();
        return out.toByteArray();
    }

    @Test void imagesAreDecodedAndCleaned() throws Exception {
        for(String format:List.of("png","jpeg")) {
            var raw=image(12,8,format);
            byte[] extended=Arrays.copyOf(raw,raw.length+200);
            Arrays.fill(extended,raw.length,extended.length,(byte)65);
            var v=validator.validate(file("Sample."+format,extended),MediaPurpose.PROFILE_PHOTO);
            assertThat(v.mime()).isEqualTo("image/"+format);
            assertThat(v.width()).isEqualTo(12);
            assertThat(v.height()).isEqualTo(8);
            assertThat(v.fileName()).isEqualTo("Sample."+format);
            assertThat(new String(v.bytes(),java.nio.charset.StandardCharsets.ISO_8859_1)).doesNotContain("A".repeat(100));
        }
    }

    @Test void rejectsInvalidNamesTypesSizesAndDimensions() throws Exception {
        var png=image(8,8,"png");
        for(var f:List.of(file("x.png",new byte[0]),file("x.png",new byte[MediaFileValidator.MAX_BYTES+1]),
                file("x.png",new byte[]{1,2}),file("x.jpg",png),file("x.bmp",image(8,8,"bmp")),
                file("x.png",image(4097,1,"png")),file("x.png",image(3000,2700,"png")),file("../x.png",png),
                file("a".repeat(201),png),file("x\n.png",png))) {
            assertThatThrownBy(() -> validator.validate(f,MediaPurpose.PROFILE_PHOTO)).isInstanceOf(BadRequestException.class);
        }
        assertThatThrownBy(() -> validator.validate(file("ok.png",png),null)).isInstanceOf(BadRequestException.class);
    }

    private byte[] pdf(int pages,boolean encrypted,boolean form) throws Exception {
        var out=new java.io.ByteArrayOutputStream();
        try(var doc=new PDDocument()) {
            for(int i=0;i<pages;i++) doc.addPage(new PDPage());
            if(encrypted) doc.protect(new org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy(
                    UUID.randomUUID().toString(),"",new org.apache.pdfbox.pdmodel.encryption.AccessPermission()));
            if(form) doc.getDocumentCatalog().setAcroForm(new org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm(doc));
            doc.save(out);
        }
        return out.toByteArray();
    }

    @Test void pdfPolicyRejectsFormsEncryptionAndOverLimitPages() throws Exception {
        var raw=pdf(50,false,false);
        assertThat(validator.validate(file("sample.PDF",raw),MediaPurpose.RESUME_PDF).bytes()).isEqualTo(raw);
        for(var bad:List.of(pdf(51,false,false),pdf(1,true,false),pdf(1,false,true),"%PDF-invalid".getBytes())) {
            assertThatThrownBy(() -> validator.validate(file("sample.pdf",bad),MediaPurpose.CERTIFICATE_PDF))
                    .isInstanceOf(BadRequestException.class);
        }
    }
}
