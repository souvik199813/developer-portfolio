package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import java.util.UUID;
public interface ContentService<Q,R> {
    PageResponse<R> list(int page,int size);
    R get(UUID id);
    R create(Q request);
    R update(UUID id,Q request);
    R status(UUID id, ContentStatusRequest request);
    void delete(UUID id,long version);
}
