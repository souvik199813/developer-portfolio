package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ResumeService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ResumeRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ResumeServiceImpl extends BaseContentService<Resume, ResumeRequest, ResumeResponse> implements ResumeService {
    public ResumeServiceImpl(ResumeRepository repository, BusinessSupport support) {
        super(repository, support, Resume.class, Resume::new, ResumeResponse::from, ResumeRequest::version);
    }
    @Override protected void apply(Resume e, ResumeRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setTitle(support.text(r.title()));
        e.setVersionLabel(support.text(r.versionLabel()));
        e.setDocument(support.reference(MediaAsset.class, r.documentId(), true));
        e.setDescription(r.description());
        if (e.getDocument().getMediaType() != MediaType.DOCUMENT) throw new BadRequestException();
    }
}
