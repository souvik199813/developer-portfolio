package com.souvik.portfolio_backend.exception;
public final class AuthenticationFailedException extends ApiException {
    public AuthenticationFailedException() { super(ErrorCode.UNAUTHORIZED); }
}
