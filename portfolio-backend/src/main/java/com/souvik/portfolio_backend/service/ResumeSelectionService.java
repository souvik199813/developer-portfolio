package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.ResumeResponse;
import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.ResumeRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ResumeSelectionService {
    private final ResumeRepository repository;private final BusinessSupport support;
    public ResumeSelectionService(ResumeRepository repository,BusinessSupport support){this.repository=repository;this.support=support;}
    @Transactional public ResumeResponse select(UUID id,Long version){
        support.lock();Resume e=repository.findById(id).orElseThrow(ResourceNotFoundException::new);BusinessSupport.version(e,version);
        if(e.getStatus()!=ContentStatus.PUBLISHED || e.getDocument().getStatus()!=MediaStatus.READY || e.getDocument().getVisibility()!=MediaVisibility.PUBLIC)throw new BadRequestException();
        repository.findByProfile_IdAndIsCurrentTrue(e.getProfile().getId()).filter(old->!old.getId().equals(id)).ifPresent(old->{old.setIsCurrent(false);repository.saveAndFlush(old);});
        e.setIsCurrent(true);e=repository.saveAndFlush(e);support.audit("SELECT_CURRENT","Resume",id);return ResumeResponse.from(e);
    }
}
