package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProfileResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    String slug,
    String fullName,
    String professionalTitle,
    String headline,
    String shortBio,
    String aboutMe,
    String currentCompany,
    String location,
    String email,
    String phone,
    Boolean emailVisible,
    Boolean phoneVisible,
    LocalDate experienceStartDate,
    AvailabilityStatus availabilityStatus,
    UUID profileImageId,
    UUID coverImageId
) {
    public static ProfileResponse from(Profile e) {
        return new ProfileResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getSlug(),
            e.getFullName(),
            e.getProfessionalTitle(),
            e.getHeadline(),
            e.getShortBio(),
            e.getAboutMe(),
            e.getCurrentCompany(),
            e.getLocation(),
            e.getEmail(),
            e.getPhone(),
            e.isEmailVisible(),
            e.isPhoneVisible(),
            e.getExperienceStartDate(),
            e.getAvailabilityStatus(),
            e.getProfileImage() == null ? null : e.getProfileImage().getId(),
            e.getCoverImage() == null ? null : e.getCoverImage().getId()
        );
    }
}
