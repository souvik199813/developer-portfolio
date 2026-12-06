package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BlogPostService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.BlogPostRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class BlogPostServiceImpl extends BaseContentService<BlogPost, BlogPostRequest, BlogPostResponse> implements BlogPostService {
    public BlogPostServiceImpl(BlogPostRepository repository, BusinessSupport support) {
        super(repository, support, BlogPost.class, BlogPost::new, BlogPostResponse::from, BlogPostRequest::version);
    }
    @Override protected void apply(BlogPost e, BlogPostRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setTitle(support.text(r.title()));
        e.setCategory(support.text(r.category()));
        e.setSummary(support.text(r.summary()));
        e.setBodyMarkdown(r.bodyMarkdown());
        e.setCoverImage(support.reference(MediaAsset.class, r.coverImageId(), false));
        e.setSeoTitle(support.text(r.seoTitle()));
        e.setMetaDescription(support.text(r.metaDescription()));
        e.setFeatured(r.featured());
        e.setDisplayOrder(r.displayOrder());
    }
}
