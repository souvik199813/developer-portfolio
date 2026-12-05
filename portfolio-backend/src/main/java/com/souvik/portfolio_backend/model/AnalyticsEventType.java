package com.souvik.portfolio_backend.model;

/** Values match the corresponding Flyway CHECK constraint. */
public enum AnalyticsEventType {
    PAGE_VIEW,
    PROJECT_VIEW,
    BLOG_VIEW,
    RESUME_DOWNLOAD,
    CONTACT_SUBMIT,
    OUTBOUND_CLICK
}
