-- V17: seed portfolio data
-- PostgreSQL; executed by Flyway in a transaction.

-- Existing Angular constants, imported as DRAFT for review.
-- No default admin account, mock contacts, fake media or assumed dates.

INSERT INTO profiles (slug, full_name, professional_title, headline, short_bio, about_me, location, email)
VALUES ('souvik-dutta', 'Souvik Dutta', 'Java Full Stack Developer', 'Building scalable, secure and modern enterprise applications.', 'Building scalable, secure and modern enterprise applications.', 'Full Stack Java Developer with 3+ years of experience building scalable web applications. Experienced in REST APIs, secure backend services, Angular integration, database optimization and application performance across social media, GST compliance and insurance domains.', 'Kolkata, West Bengal, India', 'souvikdutta384@gmail.com');

INSERT INTO social_links (profile_id, platform, label, url, icon_name)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'github', 'GitHub', 'https://github.com/souvik199813', 'github');

-- Language names are known (English, Bengali, Hindi), but V3 requires a
-- proficiency value. Add through admin after confirmation.

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'backend-development', 'Backend development', 'Backend', 'Java and Spring', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Core Java', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Java 17', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Spring Boot', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Spring MVC', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Spring Data JPA', 4);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'Hibernate', 5);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'backend-development'), 'JDBC', 6);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'frontend-development', 'Frontend development', 'Frontend', 'Web applications', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'frontend-development'), 'Angular', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'frontend-development'), 'TypeScript', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'frontend-development'), 'JavaScript', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'frontend-development'), 'HTML5', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'frontend-development'), 'CSS3', 4);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'database-development', 'Database development', 'Database', 'Relational databases', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'database-development'), 'MySQL', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'database-development'), 'SQL', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'database-development'), 'Microsoft SQL Server', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'database-development'), 'SSMS', 3);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'api-and-architecture', 'API and architecture', 'Backend', 'Enterprise integration', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'api-and-architecture'), 'REST APIs', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'api-and-architecture'), 'Microservices', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'api-and-architecture'), 'API integration', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'api-and-architecture'), 'Spring Security', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'api-and-architecture'), 'JWT', 4);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'tools-and-delivery', 'Tools and delivery', 'Tools', 'Development workflow', 4);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Git', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Maven', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'STS', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'IntelliJ IDEA', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Eclipse', 4);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'VS Code', 5);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Postman', 6);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Swagger', 7);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'tools-and-delivery'), 'Apache Tomcat', 8);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'infrastructure-and-caching', 'Infrastructure and caching', 'DevOps', 'Hands-on learning', 5);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'infrastructure-and-caching'), 'Docker', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'infrastructure-and-caching'), 'Redis', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'infrastructure-and-caching'), 'AWS (basic knowledge)', 2);

INSERT INTO skill_groups (profile_id, slug, name, category, category_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'engineering-fundamentals', 'Engineering fundamentals', 'Engineering', 'Software development', 6);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'OOP', 0);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'Collections', 1);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'Exception handling', 2);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'SDLC', 3);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'Agile', 4);

INSERT INTO skills (skill_group_id, name, display_order)
VALUES ((SELECT id FROM skill_groups WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'engineering-fundamentals'), 'System analysis', 5);

INSERT INTO experiences (profile_id, slug, company_name, job_title, location, timeline_label, description, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'hashcash', 'HashCash Consultants', 'Java Developer', 'Kolkata, India', 'Oct 2025 – Nov 2026', 'Developed social media product and advertising features, REST APIs and secure services using Java and Spring Boot. Worked on Angular integration, caching, database optimization, monitoring, troubleshooting and code reviews.', 0);

INSERT INTO experiences (profile_id, slug, company_name, job_title, location, timeline_label, description, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'e2e-rosh', 'e2e Rosh IT Solutions India Private Limited', 'Junior Software Engineer', 'Bengaluru, India', 'Jan 2023 – Oct 2025', 'Developed Java and Spring Boot applications, MySQL database operations and microservice APIs. Supported insurance customer and policy servicing, claims, renewals, JWT authentication, validations and frontend integration.', 1);

INSERT INTO projects (profile_id, slug, title, category, short_description, overview, featured, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'bescom-gst', 'BESCOM Application – GST Compliance System', 'GST compliance', 'Enterprise GST registration, invoicing, tax calculations and filing workflows.', 'A full-stack GST compliance application supporting tax-related operations and data exchange with government GST portals.', TRUE, 0);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Implemented GST registration, invoice generation, automated tax calculations and filing workflows.', 0);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Designed and integrated REST APIs for government GST portal connectivity.', 1);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Worked on SQL query optimization and caching.', 2);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Implemented JWT and Spring Security access controls; supported testing, debugging and maintenance.', 3);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Java', 0);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Spring Boot', 1);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'MySQL', 2);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'JSP', 3);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Angular', 4);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'REST APIs', 5);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'bescom-gst'), 'Spring Security', 6);

INSERT INTO projects (profile_id, slug, title, category, short_description, overview, featured, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'silk-mark', 'Silk Mark Organization of India (SMOI)', 'Product authentication', 'Silk product authentication with QR-based verification, vendor management and reporting.', 'A full-stack platform supporting silk product authentication, vendor registration and product tracking.', TRUE, 1);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Developed APIs for vendor registration, user management and product authentication.', 0);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Implemented QR code generation and scanning for product verification.', 1);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Implemented role-based access with JWT and Spring Security.', 2);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Developed grievance, online and offline payment, reporting and analytics features.', 3);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Worked on database query optimization and caching.', 4);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Java', 0);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Spring Boot', 1);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'Angular', 2);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'REST APIs', 3);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'JWT', 4);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'silk-mark'), 'SQL', 5);

INSERT INTO projects (profile_id, slug, title, category, short_description, overview, featured, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'claim-management', 'Claim Management System – Insurance Domain', 'Insurance', 'InsureMO-based claims, policy servicing, customer servicing and renewals.', 'An insurance ecosystem supporting claim lifecycle and policy-related business workflows.', TRUE, 2);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Developed and integrated REST APIs and microservices for insurance workflows.', 0);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Worked with InsureMO API operations, validations and business rules.', 1);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Implemented claim registration, validation, approval, rejection, settlement and closure workflows.', 2);

INSERT INTO project_contributions (project_id, contribution, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Supported JSON-based API integration and database operations.', 3);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Java', 0);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Spring Boot', 1);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'SQL', 2);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'Microservices', 3);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'REST APIs', 4);

INSERT INTO project_technologies (project_id, technology_name, display_order)
VALUES ((SELECT id FROM projects WHERE profile_id = (SELECT id FROM profiles WHERE slug = 'souvik-dutta') AND slug = 'claim-management'), 'InsureMO', 5);

INSERT INTO education (profile_id, slug, qualification, institution, location, start_year, end_year, timeline_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'bachelor', 'Bachelor of Computer Science', 'St. Thomas'' College of Engineering and Technology', 'Kolkata, India', 2019, 2022, '2019 – 2022', 0);

INSERT INTO education (profile_id, slug, qualification, institution, location, start_year, end_year, timeline_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'diploma', 'Diploma in Computer Science', 'Dr. B. C. Roy Polytechnic', 'Durgapur, India', 2016, 2019, '2016 – 2019', 1);

INSERT INTO certifications (profile_id, slug, title, issuer, completion_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'docker', 'Docker for Beginners: DevOps for Java Spring Boot', 'Udemy', 'August 2024', 0);

INSERT INTO certifications (profile_id, slug, title, issuer, completion_label, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'spring', 'Spring Boot Mastery Course', 'Udemy', 'April 2023', 1);

INSERT INTO achievements (profile_id, slug, title, description, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'performance', 'Application performance and process efficiency', 'Recognized for optimizing application performance and improving process efficiencies, contributing to application responsiveness and operational effectiveness.', 0);

INSERT INTO blog_posts (profile_id, slug, title, category, summary, body_markdown, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'spring-boot-rest-api', 'Designing maintainable REST APIs with Spring Boot', 'Spring Boot', 'Separate request handling, business rules and persistence for a maintainable backend.', '## Separate responsibilities

Controllers translate HTTP requests into application operations. Services enforce business rules, and repositories handle persistence. DTOs keep the public API contract independent of database entities.

## Validate and handle errors

Validate input at the API boundary and use centralized exception handling to return consistent error responses. Avoid exposing stack traces or internal database details.

## Test the contract

Use service tests for business rules, controller tests for HTTP behavior, and integration tests for database interactions. Include failure cases, not only successful requests.', 0);

INSERT INTO blog_posts (profile_id, slug, title, category, summary, body_markdown, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'angular-reusable-components', 'Building reusable Angular components', 'Angular', 'Use typed inputs, outputs and content projection to keep page templates consistent.', '## Keep components focused

A reusable card or button should render data and emit interaction events, not own a business workflow. Parent pages decide what data to pass and what actions to take.

## Design a small public API

Use signal inputs for configuration, outputs for actions and content projection when the parent supplies custom content. Keep styling and accessibility behavior inside the component.

## Verify component states

Check disabled, loading, empty and error states with automated tests and a local development showcase. Review keyboard access, mobile layouts and both themes.

```typescript
readonly label = input(''Save'');
readonly pressed = output<void>();
```', 1);

INSERT INTO blog_posts (profile_id, slug, title, category, summary, body_markdown, display_order)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'sql-performance-basics', 'Investigating slow SQL queries', 'Database', 'Measure query time, inspect execution plans and improve indexes based on evidence.', '## Identify the bottleneck

Measure database execution, network time, application processing and response serialization separately. A slow endpoint is not necessarily a slow SQL query.

## Read execution plans

Inspect joins, scanned rows, filter selectivity and existing indexes with the database execution-plan tools. Test index changes using representative data.

## Verify the result

Compare response times and resource consumption under similar workloads. Avoid unnecessary indexes, which add storage and write overhead.', 2);

INSERT INTO website_settings (profile_id, tagline, contact_email)
VALUES ((SELECT id FROM profiles WHERE slug = 'souvik-dutta'), 'Java Full Stack Developer', 'souvikdutta384@gmail.com');
