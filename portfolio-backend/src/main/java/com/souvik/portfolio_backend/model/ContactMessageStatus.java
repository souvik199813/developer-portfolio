package com.souvik.portfolio_backend.model;

/** Values match the corresponding Flyway CHECK constraint. */
public enum ContactMessageStatus {
    NEW,
    READ,
    REPLIED,
    SPAM,
    ARCHIVED
}
