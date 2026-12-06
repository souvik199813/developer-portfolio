package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProjectTechnologyService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProjectTechnologyRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProjectTechnologyServiceImpl extends BaseContentService<ProjectTechnology, ProjectTechnologyRequest, ProjectTechnologyResponse> implements ProjectTechnologyService {
    public ProjectTechnologyServiceImpl(ProjectTechnologyRepository repository, BusinessSupport support) {
        super(repository, support, ProjectTechnology.class, ProjectTechnology::new, ProjectTechnologyResponse::from, ProjectTechnologyRequest::version);
    }
    @Override protected void apply(ProjectTechnology e, ProjectTechnologyRequest r) {
        if (e.getId() != null && !e.getProject().getId().equals(r.projectId())) throw new BadRequestException();
        e.setProject(support.reference(Project.class, r.projectId(), true));
        e.setTechnologyName(support.text(r.technologyName()));
        e.setDisplayOrder(r.displayOrder());
    }
}
