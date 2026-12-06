package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.AdminRole;
import jakarta.validation.constraints.*;
public record AdministratorCreateRequest(@NotBlank @Size(max=150) String fullName,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=15,max=72) String password,@NotNull AdminRole role) {
    @Override public String toString(){return "AdministratorCreateRequest[redacted]";}
}
