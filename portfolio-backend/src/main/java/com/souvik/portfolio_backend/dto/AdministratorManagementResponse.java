package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.time.Instant;
import java.util.UUID;
public record AdministratorManagementResponse(UUID id,String fullName,String email,AdminRole role,AdminStatus status,Instant lastLoginAt,Long version) {
    public static AdministratorManagementResponse from(AdminUser e){return new AdministratorManagementResponse(e.getId(),e.getFullName(),e.getEmail(),e.getRole(),e.getStatus(),e.getLastLoginAt(),e.getVersion());}
}
