package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record ProfileRequest(
    @PositiveOrZero Long version,
    @NotBlank @Size(max = 150) @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") String slug,
    @NotBlank @Size(max = 150) String fullName,
    @NotBlank @Size(max = 200) String professionalTitle,
    @NotBlank @Size(max = 300) String headline,
    @Size(max = 1000) String shortBio,
    @Size(max = 20000) String aboutMe,
    @Size(max = 200) String currentCompany,
    @Size(max = 200) String location,
    @Size(max = 254) @Email String email,
    @Size(max = 30) String phone,
    @NotNull Boolean emailVisible,
    @NotNull Boolean phoneVisible,
    LocalDate experienceStartDate,
    @NotNull AvailabilityStatus availabilityStatus,
    UUID profileImageId,
    UUID coverImageId
) {}
