package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ExperienceAchievementService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ExperienceAchievementRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ExperienceAchievementServiceImpl extends BaseContentService<ExperienceAchievement, ExperienceAchievementRequest, ExperienceAchievementResponse> implements ExperienceAchievementService {
    public ExperienceAchievementServiceImpl(ExperienceAchievementRepository repository, BusinessSupport support) {
        super(repository, support, ExperienceAchievement.class, ExperienceAchievement::new, ExperienceAchievementResponse::from, ExperienceAchievementRequest::version);
    }
    @Override protected void apply(ExperienceAchievement e, ExperienceAchievementRequest r) {
        if (e.getId() != null && !e.getExperience().getId().equals(r.experienceId())) throw new BadRequestException();
        e.setExperience(support.reference(Experience.class, r.experienceId(), true));
        e.setAchievement(support.text(r.achievement()));
        e.setDisplayOrder(r.displayOrder());
    }
}
