package com.souvik.portfolio_backend.exception;

public final class ConflictException extends ApiException {
    public ConflictException() { super(ErrorCode.CONFLICT); }
}
