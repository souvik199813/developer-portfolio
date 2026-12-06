package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.ExperienceService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.ExperienceRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class ExperienceServiceImpl extends BaseContentService<Experience, ExperienceRequest, ExperienceResponse> implements ExperienceService {
    public ExperienceServiceImpl(ExperienceRepository repository, BusinessSupport support) {
        super(repository, support, Experience.class, Experience::new, ExperienceResponse::from, ExperienceRequest::version);
    }
    @Override protected void apply(Experience e, ExperienceRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setCompanyName(support.text(r.companyName()));
        e.setJobTitle(support.text(r.jobTitle()));
        e.setCompanyLogo(support.reference(MediaAsset.class, r.companyLogoId(), false));
        e.setEmploymentType(r.employmentType());
        e.setLocation(support.text(r.location()));
        e.setStartDate(r.startDate());
        e.setEndDate(r.endDate());
        e.setIsCurrent(r.isCurrent());
        e.setTimelineLabel(support.text(r.timelineLabel()));
        e.setDescription(r.description());
        e.setDisplayOrder(r.displayOrder());
        support.ordered(e.getStartDate(), e.getEndDate());
        if (e.getIsCurrent() && e.getEndDate() != null) throw new BadRequestException();
    }
}
