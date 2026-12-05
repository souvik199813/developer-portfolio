package com.souvik.portfolio_backend.repository;


import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.MediaAsset;
import com.souvik.portfolio_backend.model.MediaStatus;
import com.souvik.portfolio_backend.model.MediaVisibility;
import com.souvik.portfolio_backend.model.StorageProvider;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    Page<MediaAsset> findByStatusAndVisibility(MediaStatus status, MediaVisibility visibility, Pageable pageable);

    Optional<MediaAsset> findByStorageProviderAndStorageNamespaceAndStorageKey(StorageProvider storageProvider, String storageNamespace, String storageKey);
}
