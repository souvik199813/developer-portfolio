package com.souvik.portfolio_backend.exception;

public final class BadRequestException extends ApiException {
    public BadRequestException() { super(ErrorCode.BAD_REQUEST); }
}
