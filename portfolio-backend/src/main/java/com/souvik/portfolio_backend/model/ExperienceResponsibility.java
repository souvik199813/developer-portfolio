package com.souvik.portfolio_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Persistence model for public.experience_responsibilities. Expose DTOs, not this entity, from controllers. */
@Entity
@Table(name = "experience_responsibilities", schema = "public")
public class ExperienceResponsibility extends AuditableEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "experience_id", nullable = false)
    private Experience experience;

    @Column(name = "responsibility", nullable = false, columnDefinition = "text")
    private String responsibility;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    public ExperienceResponsibility() {
    }

    public Experience getExperience() {
        return experience;
    }

    public void setExperience(Experience experience) {
        this.experience = experience;
    }

    public String getResponsibility() {
        return responsibility;
    }

    public void setResponsibility(String responsibility) {
        this.responsibility = responsibility;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
