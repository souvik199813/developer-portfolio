package com.souvik.portfolio_backend.exception;

/** Internal exception; deliberately excludes provider bodies and credentials. */
public class EmailSendingException extends RuntimeException {

    public EmailSendingException(String message) {
        super(message);
    }
}
