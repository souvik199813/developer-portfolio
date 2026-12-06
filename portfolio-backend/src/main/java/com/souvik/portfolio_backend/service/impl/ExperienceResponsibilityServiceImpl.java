package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ExperienceResponsibilityService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ExperienceResponsibilityRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ExperienceResponsibilityServiceImpl extends BaseContentService<ExperienceResponsibility, ExperienceResponsibilityRequest, ExperienceResponsibilityResponse> implements ExperienceResponsibilityService {
    public ExperienceResponsibilityServiceImpl(ExperienceResponsibilityRepository repository, BusinessSupport support) {
        super(repository, support, ExperienceResponsibility.class, ExperienceResponsibility::new, ExperienceResponsibilityResponse::from, ExperienceResponsibilityRequest::version);
    }
    @Override protected void apply(ExperienceResponsibility e, ExperienceResponsibilityRequest r) {
        if (e.getId() != null && !e.getExperience().getId().equals(r.experienceId())) throw new BadRequestException();
        e.setExperience(support.reference(Experience.class, r.experienceId(), true));
        e.setResponsibility(support.text(r.responsibility()));
        e.setDisplayOrder(r.displayOrder());
    }
}
