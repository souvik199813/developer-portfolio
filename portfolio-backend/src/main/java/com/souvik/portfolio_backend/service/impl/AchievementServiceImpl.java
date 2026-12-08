package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.AchievementService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.AchievementRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class AchievementServiceImpl extends BaseContentService<Achievement, AchievementRequest, AchievementResponse> implements AchievementService {
    public AchievementServiceImpl(AchievementRepository repository, BusinessSupport support) {
        super(repository, support, Achievement.class, Achievement::new, AchievementResponse::from, AchievementRequest::version);
    }
    @Override protected void apply(Achievement e, AchievementRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setTitle(support.text(r.title()));
        e.setOrganization(support.text(r.organization()));
        e.setAchievedOn(r.achievedOn());
        e.setDescription(r.description());
        e.setCategory(r.category());
        e.setAttachment(support.media(r.attachmentId(), false, MediaType.IMAGE, MediaType.DOCUMENT));
        e.setFeatured(r.featured());
        e.setDisplayOrder(r.displayOrder());
    }
}
