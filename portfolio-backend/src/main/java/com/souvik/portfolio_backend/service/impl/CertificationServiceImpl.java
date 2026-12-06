package com.souvik.portfolio_backend.service.impl;

import com.souvik.portfolio_backend.service.BaseContentService;
import com.souvik.portfolio_backend.service.BusinessSupport;
import com.souvik.portfolio_backend.service.CertificationService;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.repository.CertificationRepository;
import com.souvik.portfolio_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

@Service
public class CertificationServiceImpl extends BaseContentService<Certification, CertificationRequest, CertificationResponse> implements CertificationService {
    public CertificationServiceImpl(CertificationRepository repository, BusinessSupport support) {
        super(repository, support, Certification.class, Certification::new, CertificationResponse::from, CertificationRequest::version);
    }
    @Override protected void apply(Certification e, CertificationRequest r) {
        if (e.getId() != null && !e.getProfile().getId().equals(r.profileId())) throw new BadRequestException();
        e.setProfile(support.reference(Profile.class, r.profileId(), true));
        e.setSlug(support.text(r.slug()));
        e.setTitle(support.text(r.title()));
        e.setIssuer(support.text(r.issuer()));
        e.setIssuedOn(r.issuedOn());
        e.setExpiresOn(r.expiresOn());
        e.setCompletionLabel(support.text(r.completionLabel()));
        e.setCredentialId(support.text(r.credentialId()));
        e.setVerificationUrl(support.https(r.verificationUrl()));
        e.setImage(support.reference(MediaAsset.class, r.imageId(), false));
        e.setDocument(support.reference(MediaAsset.class, r.documentId(), false));
        e.setFeatured(r.featured());
        e.setDisplayOrder(r.displayOrder());
        support.ordered(e.getIssuedOn(), e.getExpiresOn());
    }
}
