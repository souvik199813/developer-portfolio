package com.souvik.portfolio_backend.model;

/** Values match the corresponding Flyway CHECK constraint. */
public enum AuditOutcome {
    SUCCESS,
    FAILURE,
    DENIED
}
