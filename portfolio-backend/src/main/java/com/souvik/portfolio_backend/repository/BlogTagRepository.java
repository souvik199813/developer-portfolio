package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.BlogTag;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface BlogTagRepository extends JpaRepository<BlogTag, UUID> {
    List<BlogTag> findByBlogPost_IdOrderByDisplayOrderAscIdAsc(UUID blogPostId);
}
