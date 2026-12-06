package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.SkillService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.SkillRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class SkillServiceImpl extends BaseContentService<Skill, SkillRequest, SkillResponse> implements SkillService {
    public SkillServiceImpl(SkillRepository repository, BusinessSupport support) {
        super(repository, support, Skill.class, Skill::new, SkillResponse::from, SkillRequest::version);
    }
    @Override protected void apply(Skill e, SkillRequest r) {
        if (e.getId() != null && !e.getSkillGroup().getId().equals(r.skillGroupId())) throw new BadRequestException();
        e.setSkillGroup(support.reference(SkillGroup.class, r.skillGroupId(), true));
        e.setName(support.text(r.name()));
        e.setKnowledgeLevel(r.knowledgeLevel());
        e.setDescription(r.description());
        e.setFeatured(r.featured());
        e.setDisplayOrder(r.displayOrder());
    }
}
