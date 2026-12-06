package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.EducationService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.EducationRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class EducationServiceImpl extends BaseContentService<Education, EducationRequest, EducationResponse> implements EducationService {
    public EducationServiceImpl(EducationRepository repository, BusinessSupport support) {
        super(repository, support, Education.class, Education::new, EducationResponse::from, EducationRequest::version);
    }
    @Override protected void apply(Education e, EducationRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setQualification(support.text(r.qualification()));
        e.setInstitution(support.text(r.institution()));
        e.setSpecialization(support.text(r.specialization()));
        e.setBoardOrUniversity(support.text(r.boardOrUniversity()));
        e.setStartYear(r.startYear());
        e.setEndYear(r.endYear());
        e.setTimelineLabel(support.text(r.timelineLabel()));
        e.setGrade(support.text(r.grade()));
        e.setLocation(support.text(r.location()));
        e.setDescription(r.description());
        e.setDisplayOrder(r.displayOrder());
        support.ordered(e.getStartYear(), e.getEndYear());
    }
}
