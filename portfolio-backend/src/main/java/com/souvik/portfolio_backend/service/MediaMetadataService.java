package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.MediaAssetRepository;
import com.souvik.portfolio_backend.exception.ResourceNotFoundException;
import com.souvik.portfolio_backend.model.MediaAsset;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class MediaMetadataService {
    private final MediaAssetRepository repository; private final BusinessSupport support;
    public MediaMetadataService(MediaAssetRepository repository,BusinessSupport support){this.repository=repository;this.support=support;}
    @Transactional(readOnly=true) public PageResponse<MediaMetadataResponse> list(int page,int size){return PageResponse.from(repository.findAll(BusinessSupport.page(page,size,"id")).map(MediaMetadataResponse::from));}
    @Transactional(readOnly=true) public MediaMetadataResponse get(UUID id){return MediaMetadataResponse.from(find(id));}
    private MediaAsset find(UUID id){return repository.findById(id).orElseThrow(ResourceNotFoundException::new);}
    @Transactional public MediaMetadataResponse update(UUID id,MediaMetadataRequest r){support.lock();var e=find(id);BusinessSupport.version(e,r.version());if(e.getStatus()==com.souvik.portfolio_backend.model.MediaStatus.ARCHIVED && r.status()!=e.getStatus())throw new com.souvik.portfolio_backend.exception.ConflictException();e.setAltText(support.text(r.altText()));e.setDescription(support.text(r.description()));e.setVisibility(r.visibility());e.setStatus(r.status());e=repository.saveAndFlush(e);support.audit("UPDATE","MediaAsset",id);return MediaMetadataResponse.from(e);}
}
