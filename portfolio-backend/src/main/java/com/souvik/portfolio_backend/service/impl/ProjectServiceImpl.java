package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProjectService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProjectRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProjectServiceImpl extends BaseContentService<Project, ProjectRequest, ProjectResponse> implements ProjectService {
    public ProjectServiceImpl(ProjectRepository repository, BusinessSupport support) {
        super(repository, support, Project.class, Project::new, ProjectResponse::from, ProjectRequest::version);
    }
    @Override protected void apply(Project e, ProjectRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setTitle(support.text(r.title()));
        e.setCategory(support.text(r.category()));
        e.setShortDescription(r.shortDescription());
        e.setOverview(r.overview());
        e.setThumbnail(support.reference(MediaAsset.class, r.thumbnailId(), false));
        e.setGithubUrl(support.https(r.githubUrl()));
        e.setDemoUrl(support.https(r.demoUrl()));
        e.setStartDate(r.startDate());
        e.setEndDate(r.endDate());
        e.setFeatured(r.featured());
        e.setDisplayOrder(r.displayOrder());
        support.ordered(e.getStartDate(), e.getEndDate());
    }
}
