package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.model.StorageProvider;
public interface MediaStorageService {
    StorageProvider provider(); String namespace();
    void store(String key,byte[] bytes,String mime);
    byte[] read(StorageProvider provider,String namespace,String key);
    void delete(StorageProvider provider,String namespace,String key);
}
