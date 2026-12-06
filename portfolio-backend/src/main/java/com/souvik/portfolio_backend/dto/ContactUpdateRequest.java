package com.souvik.portfolio_backend.dto;
import jakarta.validation.constraints.*;
import com.souvik.portfolio_backend.model.ContactMessageStatus;
public record ContactUpdateRequest(@NotNull @PositiveOrZero Long version,@NotNull ContactMessageStatus status,@NotNull Boolean starred,@Size(max=5000) String replyNotes) {}
