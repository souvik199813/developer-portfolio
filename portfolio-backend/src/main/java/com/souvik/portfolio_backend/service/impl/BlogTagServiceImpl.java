package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BlogTagService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.BlogTagRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class BlogTagServiceImpl extends BaseContentService<BlogTag, BlogTagRequest, BlogTagResponse> implements BlogTagService {
    public BlogTagServiceImpl(BlogTagRepository repository, BusinessSupport support) {
        super(repository, support, BlogTag.class, BlogTag::new, BlogTagResponse::from, BlogTagRequest::version);
    }
    @Override protected void apply(BlogTag e, BlogTagRequest r) {
        if (e.getId() != null && !e.getBlogPost().getId().equals(r.blogPostId())) throw new BadRequestException();
        e.setBlogPost(support.reference(BlogPost.class, r.blogPostId(), true));
        e.setTagName(support.text(r.tagName()));
        e.setTagSlug(support.text(r.tagSlug()));
        e.setDisplayOrder(r.displayOrder());
    }
}
