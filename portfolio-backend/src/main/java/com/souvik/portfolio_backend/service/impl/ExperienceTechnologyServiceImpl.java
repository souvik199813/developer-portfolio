package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ExperienceTechnologyService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ExperienceTechnologyRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ExperienceTechnologyServiceImpl extends BaseContentService<ExperienceTechnology, ExperienceTechnologyRequest, ExperienceTechnologyResponse> implements ExperienceTechnologyService {
    public ExperienceTechnologyServiceImpl(ExperienceTechnologyRepository repository, BusinessSupport support) {
        super(repository, support, ExperienceTechnology.class, ExperienceTechnology::new, ExperienceTechnologyResponse::from, ExperienceTechnologyRequest::version);
    }
    @Override protected void apply(ExperienceTechnology e, ExperienceTechnologyRequest r) {
        if (e.getId() != null && !e.getExperience().getId().equals(r.experienceId())) throw new BadRequestException();
        e.setExperience(support.reference(Experience.class, r.experienceId(), true));
        e.setTechnologyName(support.text(r.technologyName()));
        e.setDisplayOrder(r.displayOrder());
    }
}
