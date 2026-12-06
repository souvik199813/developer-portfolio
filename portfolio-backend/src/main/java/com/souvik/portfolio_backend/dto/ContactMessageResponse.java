package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.time.Instant;
import java.util.UUID;
public record ContactMessageResponse(UUID id,UUID profileId,String senderName,String senderEmail,String subject,String message,ContactMessageStatus status,boolean starred,Instant readAt,Instant repliedAt,String replyNotes,UUID handledById,Instant createdAt,Instant updatedAt,Long version) {
    public static ContactMessageResponse from(ContactMessage e) { return new ContactMessageResponse(e.getId(),e.getProfile().getId(),e.getSenderName(),e.getSenderEmail(),e.getSubject(),e.getMessage(),e.getStatus(),e.isStarred(),e.getReadAt(),e.getRepliedAt(),e.getReplyNotes(),e.getHandledBy()==null?null:e.getHandledBy().getId(),e.getCreatedAt(),e.getUpdatedAt(),e.getVersion()); }
}
