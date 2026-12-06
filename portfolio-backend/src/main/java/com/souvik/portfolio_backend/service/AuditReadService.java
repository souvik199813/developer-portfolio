package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuditReadService {
    private final AuditLogRepository logs;public AuditReadService(AuditLogRepository logs){this.logs=logs;}
    @Transactional(readOnly=true) public PageResponse<AuditLogResponse> list(int page,int size){return PageResponse.from(logs.findAll(BusinessSupport.page(page,size,"id")).map(AuditLogResponse::from));}
}
