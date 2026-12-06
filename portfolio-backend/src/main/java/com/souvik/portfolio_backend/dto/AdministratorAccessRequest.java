package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import jakarta.validation.constraints.*;
public record AdministratorAccessRequest(@NotNull @PositiveOrZero Long version,@NotNull AdminRole role,@NotNull AdminStatus status) {}
