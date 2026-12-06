package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.SocialLinkService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.SocialLinkRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class SocialLinkServiceImpl extends BaseContentService<SocialLink, SocialLinkRequest, SocialLinkResponse> implements SocialLinkService {
    public SocialLinkServiceImpl(SocialLinkRepository repository, BusinessSupport support) {
        super(repository, support, SocialLink.class, SocialLink::new, SocialLinkResponse::from, SocialLinkRequest::version);
    }
    @Override protected void apply(SocialLink e, SocialLinkRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setPlatform(support.text(r.platform()));
        e.setLabel(support.text(r.label()));
        e.setUrl(support.https(r.url()));
        e.setIconName(support.text(r.iconName()));
        e.setDisplayOrder(r.displayOrder());
        e.setIsVisible(r.isVisible());
    }
}
