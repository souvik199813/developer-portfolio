package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.SkillGroupService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.SkillGroupRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class SkillGroupServiceImpl extends BaseContentService<SkillGroup, SkillGroupRequest, SkillGroupResponse> implements SkillGroupService {
    public SkillGroupServiceImpl(SkillGroupRepository repository, BusinessSupport support) {
        super(repository, support, SkillGroup.class, SkillGroup::new, SkillGroupResponse::from, SkillGroupRequest::version);
    }
    @Override protected void apply(SkillGroup e, SkillGroupRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setName(support.text(r.name()));
        e.setCategory(support.text(r.category()));
        e.setCategoryLabel(support.text(r.categoryLabel()));
        e.setDescription(r.description());
        e.setDisplayOrder(r.displayOrder());
    }
}
