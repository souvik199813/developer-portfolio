package com.souvik.portfolio_backend.exception;

import java.util.Objects;

/** Domain exception. Public messages are fixed by the error code, not raw input. */
public class ApiException extends RuntimeException {
    private final ErrorCode errorCode;
    public ApiException(ErrorCode errorCode) {
        super(Objects.requireNonNull(errorCode).message());
        this.errorCode = errorCode;
    }
    public ErrorCode getErrorCode() { return errorCode; }
}
