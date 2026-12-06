package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.UUID;
public record MediaMetadataResponse(UUID id,String originalFileName,MediaType mediaType,String mimeType,long fileSizeBytes,Integer width,Integer height,String altText,String description,MediaVisibility visibility,MediaStatus status,Long version) {
    public static MediaMetadataResponse from(MediaAsset e){return new MediaMetadataResponse(e.getId(),e.getOriginalFileName(),e.getMediaType(),e.getMimeType(),e.getFileSizeBytes(),e.getWidth(),e.getHeight(),e.getAltText(),e.getDescription(),e.getVisibility(),e.getStatus(),e.getVersion());}
}
