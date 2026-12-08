package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProfileService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProfileRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProfileServiceImpl extends BaseContentService<Profile, ProfileRequest, ProfileResponse> implements ProfileService {
    public ProfileServiceImpl(ProfileRepository repository, BusinessSupport support) {
        super(repository, support, Profile.class, Profile::new, ProfileResponse::from, ProfileRequest::version);
    }
    @Override protected void apply(Profile e, ProfileRequest r) {
        e.setSlug(support.text(r.slug()));
        e.setFullName(support.text(r.fullName()));
        e.setProfessionalTitle(support.text(r.professionalTitle()));
        e.setHeadline(support.text(r.headline()));
        e.setShortBio(r.shortBio());
        e.setAboutMe(r.aboutMe());
        e.setCurrentCompany(support.text(r.currentCompany()));
        e.setLocation(support.text(r.location()));
        e.setEmail(support.email(r.email()));
        e.setPhone(support.text(r.phone()));
        e.setEmailVisible(r.emailVisible());
        e.setPhoneVisible(r.phoneVisible());
        e.setExperienceStartDate(r.experienceStartDate());
        e.setAvailabilityStatus(r.availabilityStatus());
        e.setProfileImage(support.media(r.profileImageId(), false, MediaType.IMAGE));
        e.setCoverImage(support.media(r.coverImageId(), false, MediaType.IMAGE));
        if ((e.isEmailVisible() && e.getEmail() == null) || (e.isPhoneVisible() && e.getPhone() == null)) throw new BadRequestException();
    }
}
