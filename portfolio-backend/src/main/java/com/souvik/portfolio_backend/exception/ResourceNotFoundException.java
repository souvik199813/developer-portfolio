package com.souvik.portfolio_backend.exception;

public final class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException() { super(ErrorCode.NOT_FOUND); }
}
