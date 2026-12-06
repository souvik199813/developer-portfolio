package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.exception.BadRequestException;
import jakarta.persistence.EntityManager;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import org.springframework.stereotype.Component;

/** Explicit public projection. Never serialize JPA entities or arbitrary admin JSON. */
@Component
public class SnapshotProjection {
    private final EntityManager em;
    public SnapshotProjection(EntityManager em) { this.em=em; }
    public Map<String,Object> build(Profile profile) {
        UUID id=profile.getId(); Map<String,Object> payload=new LinkedHashMap<>();
        payload.put("profile", project(profile));
        payload.put("profile-languages", rows(ProfileLanguage.class, "e.profile.id = :id and e.isVisible = true", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("social-links", rows(SocialLink.class, "e.profile.id = :id and e.isVisible = true", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("skill-groups", rows(SkillGroup.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("skills", rows(Skill.class, "e.skillGroup.profile.id = :id and e.status = :published and e.skillGroup.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("experiences", rows(Experience.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("experience-responsibilities", rows(ExperienceResponsibility.class, "e.experience.profile.id = :id and e.experience.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("experience-technologies", rows(ExperienceTechnology.class, "e.experience.profile.id = :id and e.experience.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("experience-achievements", rows(ExperienceAchievement.class, "e.experience.profile.id = :id and e.experience.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("projects", rows(Project.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("project-contributions", rows(ProjectContribution.class, "e.project.profile.id = :id and e.project.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("project-technologies", rows(ProjectTechnology.class, "e.project.profile.id = :id and e.project.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("project-media", rows(ProjectMedia.class, "e.project.profile.id = :id and e.project.status = :published", "e.displayOrder, e.id", id).stream().filter(e -> publicMedia(e.getMediaAsset()) != null).map(this::project).toList());
        payload.put("education", rows(Education.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("certifications", rows(Certification.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("achievements", rows(Achievement.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("blog-posts", rows(BlogPost.class, "e.profile.id = :id and e.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("blog-tags", rows(BlogTag.class, "e.blogPost.profile.id = :id and e.blogPost.status = :published", "e.displayOrder, e.id", id).stream().map(this::project).toList());
        payload.put("resumes", rows(Resume.class, "e.profile.id = :id and e.status = :published and e.isCurrent = true", "e.id", id).stream().filter(e -> publicMedia(e.getDocument()) != null).map(this::project).toList());
        payload.put("website-settings", rows(WebsiteSettings.class, "e.profile.id = :id", "e.id", id).stream().map(this::project).toList());
        return payload;
    }
    private <E> List<E> rows(Class<E> type,String where,String order,UUID id) {
        var q=em.createQuery("select e from "+type.getSimpleName()+" e where "+where+" order by "+order,type).setParameter("id",id).setMaxResults(1001);
        if (where.contains(":published")) q.setParameter("published",ContentStatus.PUBLISHED);
        List<E> rows=q.getResultList(); if(rows.size()>1000) throw new BadRequestException(); return rows;
    }
    private static Object jsonScalar(Object value) {
        if(value instanceof Enum<?> e) return e.name();
        if(value instanceof TemporalAccessor || value instanceof UUID) return value.toString();
        return value;
    }
    private static String publicMedia(MediaAsset asset) {
        return asset!=null && asset.getStatus()==MediaStatus.READY && asset.getVisibility()==MediaVisibility.PUBLIC ? asset.getId().toString():null;
    }
    private Map<String,Object> project(Profile e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("fullName", jsonScalar(e.getFullName()));
        m.put("professionalTitle", jsonScalar(e.getProfessionalTitle()));
        m.put("headline", jsonScalar(e.getHeadline()));
        m.put("shortBio", jsonScalar(e.getShortBio()));
        m.put("aboutMe", jsonScalar(e.getAboutMe()));
        m.put("currentCompany", jsonScalar(e.getCurrentCompany()));
        m.put("location", jsonScalar(e.getLocation()));
        m.put("experienceStartDate", jsonScalar(e.getExperienceStartDate()));
        m.put("availabilityStatus", jsonScalar(e.getAvailabilityStatus()));
        m.put("profileImageId", publicMedia(e.getProfileImage()));
        m.put("coverImageId", publicMedia(e.getCoverImage()));
        if (e.isEmailVisible()) m.put("email", e.getEmail());
        if (e.isPhoneVisible()) m.put("phone", e.getPhone());
        return m;
    }

    private Map<String,Object> project(ProfileLanguage e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("languageCode", jsonScalar(e.getLanguageCode()));
        m.put("languageName", jsonScalar(e.getLanguageName()));
        m.put("proficiency", jsonScalar(e.getProficiency()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(SocialLink e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("platform", jsonScalar(e.getPlatform()));
        m.put("label", jsonScalar(e.getLabel()));
        m.put("url", jsonScalar(e.getUrl()));
        m.put("iconName", jsonScalar(e.getIconName()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(SkillGroup e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("name", jsonScalar(e.getName()));
        m.put("category", jsonScalar(e.getCategory()));
        m.put("categoryLabel", jsonScalar(e.getCategoryLabel()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Skill e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("skillGroupId", e.getSkillGroup().getId().toString());
        m.put("name", jsonScalar(e.getName()));
        m.put("knowledgeLevel", jsonScalar(e.getKnowledgeLevel()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("featured", jsonScalar(e.isFeatured()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Experience e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("companyName", jsonScalar(e.getCompanyName()));
        m.put("jobTitle", jsonScalar(e.getJobTitle()));
        m.put("companyLogoId", publicMedia(e.getCompanyLogo()));
        m.put("employmentType", jsonScalar(e.getEmploymentType()));
        m.put("location", jsonScalar(e.getLocation()));
        m.put("startDate", jsonScalar(e.getStartDate()));
        m.put("endDate", jsonScalar(e.getEndDate()));
        m.put("isCurrent", jsonScalar(e.getIsCurrent()));
        m.put("timelineLabel", jsonScalar(e.getTimelineLabel()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ExperienceResponsibility e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("experienceId", e.getExperience().getId().toString());
        m.put("responsibility", jsonScalar(e.getResponsibility()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ExperienceTechnology e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("experienceId", e.getExperience().getId().toString());
        m.put("technologyName", jsonScalar(e.getTechnologyName()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ExperienceAchievement e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("experienceId", e.getExperience().getId().toString());
        m.put("achievement", jsonScalar(e.getAchievement()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Project e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("title", jsonScalar(e.getTitle()));
        m.put("category", jsonScalar(e.getCategory()));
        m.put("shortDescription", jsonScalar(e.getShortDescription()));
        m.put("overview", jsonScalar(e.getOverview()));
        m.put("thumbnailId", publicMedia(e.getThumbnail()));
        m.put("githubUrl", jsonScalar(e.getGithubUrl()));
        m.put("demoUrl", jsonScalar(e.getDemoUrl()));
        m.put("startDate", jsonScalar(e.getStartDate()));
        m.put("endDate", jsonScalar(e.getEndDate()));
        m.put("featured", jsonScalar(e.isFeatured()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ProjectContribution e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("projectId", e.getProject().getId().toString());
        m.put("contribution", jsonScalar(e.getContribution()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ProjectTechnology e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("projectId", e.getProject().getId().toString());
        m.put("technologyName", jsonScalar(e.getTechnologyName()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(ProjectMedia e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("projectId", e.getProject().getId().toString());
        m.put("mediaAssetId", publicMedia(e.getMediaAsset()));
        m.put("caption", jsonScalar(e.getCaption()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Education e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("qualification", jsonScalar(e.getQualification()));
        m.put("institution", jsonScalar(e.getInstitution()));
        m.put("specialization", jsonScalar(e.getSpecialization()));
        m.put("boardOrUniversity", jsonScalar(e.getBoardOrUniversity()));
        m.put("startYear", jsonScalar(e.getStartYear()));
        m.put("endYear", jsonScalar(e.getEndYear()));
        m.put("timelineLabel", jsonScalar(e.getTimelineLabel()));
        m.put("grade", jsonScalar(e.getGrade()));
        m.put("location", jsonScalar(e.getLocation()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Certification e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("title", jsonScalar(e.getTitle()));
        m.put("issuer", jsonScalar(e.getIssuer()));
        m.put("issuedOn", jsonScalar(e.getIssuedOn()));
        m.put("expiresOn", jsonScalar(e.getExpiresOn()));
        m.put("completionLabel", jsonScalar(e.getCompletionLabel()));
        m.put("verificationUrl", jsonScalar(e.getVerificationUrl()));
        m.put("imageId", publicMedia(e.getImage()));
        m.put("documentId", publicMedia(e.getDocument()));
        m.put("featured", jsonScalar(e.isFeatured()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Achievement e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("title", jsonScalar(e.getTitle()));
        m.put("organization", jsonScalar(e.getOrganization()));
        m.put("achievedOn", jsonScalar(e.getAchievedOn()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("category", jsonScalar(e.getCategory()));
        m.put("attachmentId", publicMedia(e.getAttachment()));
        m.put("featured", jsonScalar(e.isFeatured()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(BlogPost e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("slug", jsonScalar(e.getSlug()));
        m.put("title", jsonScalar(e.getTitle()));
        m.put("category", jsonScalar(e.getCategory()));
        m.put("summary", jsonScalar(e.getSummary()));
        m.put("bodyMarkdown", jsonScalar(e.getBodyMarkdown()));
        m.put("coverImageId", publicMedia(e.getCoverImage()));
        m.put("seoTitle", jsonScalar(e.getSeoTitle()));
        m.put("metaDescription", jsonScalar(e.getMetaDescription()));
        m.put("featured", jsonScalar(e.isFeatured()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(BlogTag e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("blogPostId", e.getBlogPost().getId().toString());
        m.put("tagName", jsonScalar(e.getTagName()));
        m.put("tagSlug", jsonScalar(e.getTagSlug()));
        m.put("displayOrder", jsonScalar(e.getDisplayOrder()));
        return m;
    }

    private Map<String,Object> project(Resume e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("title", jsonScalar(e.getTitle()));
        m.put("versionLabel", jsonScalar(e.getVersionLabel()));
        m.put("documentId", publicMedia(e.getDocument()));
        m.put("description", jsonScalar(e.getDescription()));
        m.put("isCurrent", e.getIsCurrent());
        return m;
    }

    private Map<String,Object> project(WebsiteSettings e) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", e.getId().toString());
        m.put("tagline", jsonScalar(e.getTagline()));
        m.put("logoId", publicMedia(e.getLogo()));
        m.put("faviconId", publicMedia(e.getFavicon()));
        m.put("defaultTheme", jsonScalar(e.getDefaultTheme()));
        m.put("accentColor", jsonScalar(e.getAccentColor()));
        m.put("contactFormEnabled", jsonScalar(e.isContactFormEnabled()));
        m.put("seoTitle", jsonScalar(e.getSeoTitle()));
        m.put("metaDescription", jsonScalar(e.getMetaDescription()));
        m.put("seoKeywords", e.getSeoKeywords());
        m.put("socialImageId", publicMedia(e.getSocialImage()));
        m.put("maintenanceMode", jsonScalar(e.isMaintenanceMode()));
        return m;
    }
}
