package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.time.Instant;
import java.util.UUID;
public record AuditLogResponse(UUID id,UUID adminUserId,String action,String entityType,UUID entityId,AuditOutcome outcome,Instant occurredAt) {
    public static AuditLogResponse from(AuditLog e){return new AuditLogResponse(e.getId(),e.getAdminUser()==null?null:e.getAdminUser().getId(),e.getAction(),e.getEntityType(),e.getEntityId(),e.getOutcome(),e.getOccurredAt());}
}
