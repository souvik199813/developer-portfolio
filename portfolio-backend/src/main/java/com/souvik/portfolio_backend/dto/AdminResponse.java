package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.AdminUser;
import java.util.UUID;
public record AdminResponse(UUID id, String fullName, String email, String role) {
    public static AdminResponse from(AdminUser user) {
        return new AdminResponse(user.getId(),user.getFullName(),user.getEmail(),user.getRole().name());
    }
}
