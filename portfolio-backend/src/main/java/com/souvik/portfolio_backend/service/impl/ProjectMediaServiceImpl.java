package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ProjectMediaService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ProjectMediaRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ProjectMediaServiceImpl extends BaseContentService<ProjectMedia, ProjectMediaRequest, ProjectMediaResponse> implements ProjectMediaService {
    public ProjectMediaServiceImpl(ProjectMediaRepository repository, BusinessSupport support) {
        super(repository, support, ProjectMedia.class, ProjectMedia::new, ProjectMediaResponse::from, ProjectMediaRequest::version);
    }
    @Override protected void apply(ProjectMedia e, ProjectMediaRequest r) {
        if (e.getId() != null && !e.getProject().getId().equals(r.projectId())) throw new BadRequestException();
        e.setProject(support.reference(Project.class, r.projectId(), true));
        e.setMediaAsset(support.reference(MediaAsset.class, r.mediaAssetId(), true));
        e.setCaption(support.text(r.caption()));
        e.setDisplayOrder(r.displayOrder());
    }
}
