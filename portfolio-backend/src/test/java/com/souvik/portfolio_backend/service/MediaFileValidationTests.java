package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.model.MediaPurpose;
import com.souvik.portfolio_backend.exception.BadRequestException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;
class MediaFileValidationTests {
    @Test void rejectsDisguisedFile(){var f=new MockMultipartFile("file","bad.png","image/png","not image".getBytes());assertThrows(BadRequestException.class,()->new MediaFileValidator().validate(f,MediaPurpose.PROFILE_PHOTO));}
    @Test void validImageIsDecodedAndReencoded() throws Exception {var b=new ByteArrayOutputStream();ImageIO.write(new BufferedImage(12,8,BufferedImage.TYPE_INT_RGB),"png",b);var f=new MockMultipartFile("file","test.png","image/png",b.toByteArray());var v=new MediaFileValidator().validate(f,MediaPurpose.PROFILE_PHOTO);assertEquals(12,v.width());assertEquals(8,v.height());assertEquals("image/png",v.mime());}
    @Test void publicAccessOnlyRecognizesActualMediaFields(){String id=UUID.randomUUID().toString();assertFalse(MediaFileService.referenced(Map.of("profile",Map.of("headline",id)),id,false));assertTrue(MediaFileService.referenced(Map.of("profile",Map.of("profileImageId",id)),id,false));assertFalse(MediaFileService.referenced(Map.of("profile",Map.of("profileImageId",id)),id,true));assertTrue(MediaFileService.referenced(Map.of("resumes",List.of(Map.of("documentId",id))),id,true));}
}
