package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProfileLanguageService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProfileLanguageRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProfileLanguageServiceImpl extends BaseContentService<ProfileLanguage, ProfileLanguageRequest, ProfileLanguageResponse> implements ProfileLanguageService {
    public ProfileLanguageServiceImpl(ProfileLanguageRepository repository, BusinessSupport support) {
        super(repository, support, ProfileLanguage.class, ProfileLanguage::new, ProfileLanguageResponse::from, ProfileLanguageRequest::version);
    }
    @Override protected void apply(ProfileLanguage e, ProfileLanguageRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setLanguageCode(support.text(r.languageCode()));
        e.setLanguageName(support.text(r.languageName()));
        e.setProficiency(r.proficiency());
        e.setDisplayOrder(r.displayOrder());
        e.setIsVisible(r.isVisible());
    }
}
