package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.WebsiteSettingsService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.WebsiteSettingsRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class WebsiteSettingsServiceImpl extends BaseContentService<WebsiteSettings, WebsiteSettingsRequest, WebsiteSettingsResponse> implements WebsiteSettingsService {
    public WebsiteSettingsServiceImpl(WebsiteSettingsRepository repository, BusinessSupport support) {
        super(repository, support, WebsiteSettings.class, WebsiteSettings::new, WebsiteSettingsResponse::from, WebsiteSettingsRequest::version);
    }
    @Override protected void apply(WebsiteSettings e, WebsiteSettingsRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setTagline(support.text(r.tagline()));
        e.setLogo(support.reference(MediaAsset.class, r.logoId(), false));
        e.setFavicon(support.reference(MediaAsset.class, r.faviconId(), false));
        e.setDefaultTheme(r.defaultTheme());
        e.setAccentColor(support.text(r.accentColor()));
        e.setNavigation(support.boundedJson(r.navigation()));
        e.setHomepage(support.boundedJson(r.homepage()));
        e.setContactEmail(support.email(r.contactEmail()));
        e.setContactFormEnabled(r.contactFormEnabled());
        e.setSeoTitle(support.text(r.seoTitle()));
        e.setMetaDescription(support.text(r.metaDescription()));
        e.setSeoKeywords(support.boundedJson(r.seoKeywords()));
        e.setSocialImage(support.reference(MediaAsset.class, r.socialImageId(), false));
        e.setRememberSessions(r.rememberSessions());
        e.setContactNotifications(r.contactNotifications());
        e.setActivityNotifications(r.activityNotifications());
        e.setPublishingNotes(support.text(r.publishingNotes()));
        e.setMaintenanceMode(r.maintenanceMode());
    }
}
