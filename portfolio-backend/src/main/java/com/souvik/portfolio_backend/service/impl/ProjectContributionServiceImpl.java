package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProjectContributionService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProjectContributionRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProjectContributionServiceImpl extends BaseContentService<ProjectContribution, ProjectContributionRequest, ProjectContributionResponse> implements ProjectContributionService {
    public ProjectContributionServiceImpl(ProjectContributionRepository repository, BusinessSupport support) {
        super(repository, support, ProjectContribution.class, ProjectContribution::new, ProjectContributionResponse::from, ProjectContributionRequest::version);
    }
    @Override protected void apply(ProjectContribution e, ProjectContributionRequest r) {
        if (e.getId() != null && !e.getProject().getId().equals(r.projectId())) throw new BadRequestException();
        e.setProject(support.reference(Project.class, r.projectId(), true));
        e.setContribution(support.text(r.contribution()));
        e.setDisplayOrder(r.displayOrder());
    }
}
