package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
public record ContactReplyRequest(@NotNull @PositiveOrZero Long version,@NotBlank @Size(max=5000) String message){}
