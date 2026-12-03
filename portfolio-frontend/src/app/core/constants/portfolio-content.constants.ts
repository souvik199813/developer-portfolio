import type { SkillItem, TimelineItem } from '../../shared/models/ui.model';
import type { PortfolioProject, EducationItem, CertificationItem, AchievementItem, BlogArticle } from '../models/portfolio-content.model';

// Static content for Phase 9. Later, the API will supply these same typed models.
export const PROFESSIONAL_SUMMARY = 'Full Stack Java Developer with 3+ years of experience building scalable web applications. Experienced in REST APIs, secure backend services, Angular integration, database optimization and application performance across social media, GST compliance and insurance domains.';
export const LANGUAGES = ['English', 'Bengali', 'Hindi'] as const;
export const SKILLS: readonly SkillItem[] = [
  { name: 'Backend development', category: 'Java and Spring', technologies: ['Core Java', 'Java 17', 'Spring Boot', 'Spring MVC', 'Spring Data JPA', 'Hibernate', 'JDBC'] },
  { name: 'Frontend development', category: 'Web applications', technologies: ['Angular', 'TypeScript', 'JavaScript', 'HTML5', 'CSS3'] },
  { name: 'Database development', category: 'Relational databases', technologies: ['MySQL', 'SQL', 'Microsoft SQL Server', 'SSMS'] },
  { name: 'API and architecture', category: 'Enterprise integration', technologies: ['REST APIs', 'Microservices', 'API integration', 'Spring Security', 'JWT'] },
  { name: 'Tools and delivery', category: 'Development workflow', technologies: ['Git', 'Maven', 'STS', 'IntelliJ IDEA', 'Eclipse', 'VS Code', 'Postman', 'Swagger', 'Apache Tomcat'] },
  { name: 'Infrastructure and caching', category: 'Hands-on learning', technologies: ['Docker', 'Redis', 'AWS (basic knowledge)'] },
  { name: 'Engineering fundamentals', category: 'Software development', technologies: ['OOP', 'Collections', 'Exception handling', 'SDLC', 'Agile', 'System analysis'] }
];
export const EXPERIENCE: readonly TimelineItem[] = [
  { id: 'hashcash', title: 'Java Developer', organization: 'HashCash Consultants · Kolkata, India', period: 'Oct 2025 – Nov 2026', description: 'Developed social media product and advertising features, REST APIs and secure services using Java and Spring Boot. Worked on Angular integration, caching, database optimization, monitoring, troubleshooting and code reviews.' },
  { id: 'e2e-rosh', title: 'Junior Software Engineer', organization: 'e2e Rosh IT Solutions India Private Limited · Bengaluru, India', period: 'Jan 2023 – Oct 2025', description: 'Developed Java and Spring Boot applications, MySQL database operations and microservice APIs. Supported insurance customer and policy servicing, claims, renewals, JWT authentication, validations and frontend integration.' }
];
export const PROJECTS: readonly PortfolioProject[] = [
  { id: 'bescom-gst', title: 'BESCOM Application – GST Compliance System', description: 'Enterprise GST registration, invoicing, tax calculations and filing workflows.', category: 'GST compliance', technologies: ['Java', 'Spring Boot', 'MySQL', 'JSP', 'Angular', 'REST APIs', 'Spring Security'], overview: 'A full-stack GST compliance application supporting tax-related operations and data exchange with government GST portals.', featured: true, contributions: ['Implemented GST registration, invoice generation, automated tax calculations and filing workflows.', 'Designed and integrated REST APIs for government GST portal connectivity.', 'Worked on SQL query optimization and caching.', 'Implemented JWT and Spring Security access controls; supported testing, debugging and maintenance.'] },
  { id: 'silk-mark', title: 'Silk Mark Organization of India (SMOI)', description: 'Silk product authentication with QR-based verification, vendor management and reporting.', category: 'Product authentication', technologies: ['Java', 'Spring Boot', 'Angular', 'REST APIs', 'JWT', 'SQL'], overview: 'A full-stack platform supporting silk product authentication, vendor registration and product tracking.', featured: true, contributions: ['Developed APIs for vendor registration, user management and product authentication.', 'Implemented QR code generation and scanning for product verification.', 'Implemented role-based access with JWT and Spring Security.', 'Developed grievance, online and offline payment, reporting and analytics features.', 'Worked on database query optimization and caching.'] },
  { id: 'claim-management', title: 'Claim Management System – Insurance Domain', description: 'InsureMO-based claims, policy servicing, customer servicing and renewals.', category: 'Insurance', technologies: ['Java', 'Spring Boot', 'SQL', 'Microservices', 'REST APIs', 'InsureMO'], overview: 'An insurance ecosystem supporting claim lifecycle and policy-related business workflows.', featured: true, contributions: ['Developed and integrated REST APIs and microservices for insurance workflows.', 'Worked with InsureMO API operations, validations and business rules.', 'Implemented claim registration, validation, approval, rejection, settlement and closure workflows.', 'Supported JSON-based API integration and database operations.'] }
];
export const EDUCATION: readonly EducationItem[] = [
  { id: 'bachelor', qualification: 'Bachelor of Computer Science', institution: "St. Thomas' College of Engineering and Technology", location: 'Kolkata, India', period: '2019 – 2022' },
  { id: 'diploma', qualification: 'Diploma in Computer Science', institution: 'Dr. B. C. Roy Polytechnic', location: 'Durgapur, India', period: '2016 – 2019' }
];
export const CERTIFICATIONS: readonly CertificationItem[] = [
  { id: 'docker', title: 'Docker for Beginners: DevOps for Java Spring Boot', issuer: 'Udemy', date: 'August 2024' },
  { id: 'spring', title: 'Spring Boot Mastery Course', issuer: 'Udemy', date: 'April 2023' }
];
export const ACHIEVEMENTS: readonly AchievementItem[] = [
  { id: 'performance', title: 'Application performance and process efficiency', description: 'Recognized for optimizing application performance and improving process efficiencies, contributing to application responsiveness and operational effectiveness.' }
];
// Sample editorial content for review. Keep only articles you approve for publication.
export const BLOG_ARTICLES: readonly BlogArticle[] = [
  { id: 'spring-boot-rest-api', title: 'Designing maintainable REST APIs with Spring Boot', category: 'Spring Boot', summary: 'Separate request handling, business rules and persistence for a maintainable backend.', sections: [
    { heading: 'Separate responsibilities', body: 'Controllers translate HTTP requests into application operations. Services enforce business rules, and repositories handle persistence. DTOs keep the public API contract independent of database entities.' },
    { heading: 'Validate and handle errors', body: 'Validate input at the API boundary and use centralized exception handling to return consistent error responses. Avoid exposing stack traces or internal database details.' },
    { heading: 'Test the contract', body: 'Use service tests for business rules, controller tests for HTTP behavior, and integration tests for database interactions. Include failure cases, not only successful requests.' }
  ] },
  { id: 'angular-reusable-components', title: 'Building reusable Angular components', category: 'Angular', summary: 'Use typed inputs, outputs and content projection to keep page templates consistent.', sections: [
    { heading: 'Keep components focused', body: 'A reusable card or button should render data and emit interaction events, not own a business workflow. Parent pages decide what data to pass and what actions to take.' },
    { heading: 'Design a small public API', body: 'Use signal inputs for configuration, outputs for actions and content projection when the parent supplies custom content. Keep styling and accessibility behavior inside the component.' },
    { heading: 'Verify component states', body: 'Check disabled, loading, empty and error states with automated tests and a local development showcase. Review keyboard access, mobile layouts and both themes.' }
  ], code: "readonly label = input('Save');\nreadonly pressed = output<void>();" },
  { id: 'sql-performance-basics', title: 'Investigating slow SQL queries', category: 'Database', summary: 'Measure query time, inspect execution plans and improve indexes based on evidence.', sections: [
    { heading: 'Identify the bottleneck', body: 'Measure database execution, network time, application processing and response serialization separately. A slow endpoint is not necessarily a slow SQL query.' },
    { heading: 'Read execution plans', body: 'Inspect joins, scanned rows, filter selectivity and existing indexes with the database execution-plan tools. Test index changes using representative data.' },
    { heading: 'Verify the result', body: 'Compare response times and resource consumption under similar workloads. Avoid unnecessary indexes, which add storage and write overhead.' }
  ] }
];
export const PORTFOLIO_REPOSITORY_URL = 'https://github.com/souvik199813/developer-portfolio';
