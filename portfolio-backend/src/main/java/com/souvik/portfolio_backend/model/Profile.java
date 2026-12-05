package com.souvik.portfolio_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Persistence model for public.profiles. Expose DTOs, not this entity, from controllers. */
@Entity
@Table(name = "profiles", schema = "public")
public class Profile extends PublishableEntity {
    @Column(name = "slug", nullable = false, length = 150)
    private String slug;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "professional_title", nullable = false, length = 200)
    private String professionalTitle;

    @Column(name = "headline", nullable = false, length = 300)
    private String headline;

    @Column(name = "short_bio", nullable = true, length = 1000)
    private String shortBio;

    @Column(name = "about_me", nullable = true, columnDefinition = "text")
    private String aboutMe;

    @Column(name = "current_company", nullable = true, length = 200)
    private String currentCompany;

    @Column(name = "location", nullable = true, length = 200)
    private String location;

    @Column(name = "email", nullable = true, length = 254)
    private String email;

    @Column(name = "phone", nullable = true, length = 30)
    private String phone;

    @Column(name = "email_visible", nullable = false)
    private boolean emailVisible = false;

    @Column(name = "phone_visible", nullable = false)
    private boolean phoneVisible = false;

    @Column(name = "experience_start_date", nullable = true)
    private LocalDate experienceStartDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 30)
    private AvailabilityStatus availabilityStatus = AvailabilityStatus.NOT_SPECIFIED;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "profile_image_id", nullable = true)
    private MediaAsset profileImage;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "cover_image_id", nullable = true)
    private MediaAsset coverImage;

    public Profile() {
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getProfessionalTitle() {
        return professionalTitle;
    }

    public void setProfessionalTitle(String professionalTitle) {
        this.professionalTitle = professionalTitle;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getShortBio() {
        return shortBio;
    }

    public void setShortBio(String shortBio) {
        this.shortBio = shortBio;
    }

    public String getAboutMe() {
        return aboutMe;
    }

    public void setAboutMe(String aboutMe) {
        this.aboutMe = aboutMe;
    }

    public String getCurrentCompany() {
        return currentCompany;
    }

    public void setCurrentCompany(String currentCompany) {
        this.currentCompany = currentCompany;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isEmailVisible() {
        return emailVisible;
    }

    public void setEmailVisible(boolean emailVisible) {
        this.emailVisible = emailVisible;
    }

    public boolean isPhoneVisible() {
        return phoneVisible;
    }

    public void setPhoneVisible(boolean phoneVisible) {
        this.phoneVisible = phoneVisible;
    }

    public LocalDate getExperienceStartDate() {
        return experienceStartDate;
    }

    public void setExperienceStartDate(LocalDate experienceStartDate) {
        this.experienceStartDate = experienceStartDate;
    }

    public AvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(AvailabilityStatus availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public MediaAsset getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(MediaAsset profileImage) {
        this.profileImage = profileImage;
    }

    public MediaAsset getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(MediaAsset coverImage) {
        this.coverImage = coverImage;
    }
}
