package com.souvik.portfolio_backend.support;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.service.*;
import com.souvik.portfolio_backend.service.impl.*;
import com.souvik.portfolio_backend.support.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import com.souvik.portfolio_backend.controller.*;
import com.souvik.portfolio_backend.security.*;
import com.souvik.portfolio_backend.config.*;
import com.souvik.portfolio_backend.exception.GlobalExceptionHandler;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BackendFixture {
    protected abstract int phase();
    protected static final String AUTH = "/api/v1/auth", ADMIN = "/api/v1/admin/";
    protected static final String USERS = ADMIN + "super/administrators";
    protected static final JsonMapper JSON = JsonMapper.builder().build();
    protected final String password = UUID.randomUUID().toString();
    protected IsolatedTestEnvironment isolated;
    protected ConfigurableApplicationContext db;
    private AnnotationConfigWebApplicationContext web;
    protected MockMvc mvc;
    protected JdbcTemplate sql;
    protected AdminUserRepository users;
    protected PasswordEncoder encoder;
    protected AdminUser owner;
    protected String bearer;
    protected EmailService delivery;
    protected EmailNotifications mail;
    protected Path directory;
    private String hash;

    @BeforeAll
    void startBackend(@TempDir Path media) throws Exception {
        directory = media;
        isolated = IsolatedTestEnvironment.start("11.21." + phase());
        db = isolated.persistenceContext(Database.class, media);
        sql = db.getBean(JdbcTemplate.class);
        users = db.getBean(AdminUserRepository.class);
        encoder = db.getBean(PasswordEncoder.class);
        delivery = db.getBean(EmailService.class);
        mail = db.getBean(EmailNotifications.class);
        hash = encoder.encode(password);
        assertThat(sql.queryForObject("select current_database()", String.class)).isEqualTo(isolated.databaseName());
        web = new AnnotationConfigWebApplicationContext();
        web.setEnvironment(db.getEnvironment());
        web.setParent(db);
        web.setServletContext(new MockServletContext());
        web.register(Web.class);
        web.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(web).apply(springSecurity()).build();
        owner = account(AdminRole.SUPER_ADMIN);
        bearer = login(owner.getEmail(), password).get("accessToken").asString();
    }

    @BeforeEach
    void resetProvider() {
        reset(delivery, mail);
        when(delivery.isEnabled()).thenReturn(true);
        when(delivery.sendHtmlEmail(any())).thenReturn("accepted");
    }

    @AfterAll
    void closeBackend() {
        try (var environment = isolated; var database = db; var servlet = web) {
            // Close in reverse dependency order even after a failed setup.
        }
    }

    protected AdminUser account(AdminRole role) {
        var user = new AdminUser();
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setFullName("Synthetic administrator");
        user.setPasswordHash(hash);
        user.setRole(role);
        return users.saveAndFlush(user);
    }

    protected JsonNode login(String email, String secret) throws Exception {
        return call(post(AUTH + "/login"), Map.of("email",email,"password",secret), null, 200).get("data");
    }

    protected JsonNode api(AbstractMockHttpServletRequestBuilder<?> request, Object body, int expected) throws Exception {
        return call(request, body, bearer, expected);
    }

    protected JsonNode call(AbstractMockHttpServletRequestBuilder<?> request, Object body, String jwt, int expected) throws Exception {
        if (jwt != null) request.header("Authorization", "Bearer " + jwt);
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsBytes(body));
        var response = mvc.perform(request).andReturn().getResponse();
        assertThat(response.getStatus()).as("HTTP status").isEqualTo(expected);
        if (response.getContentAsByteArray().length == 0) return null;
        var result = JSON.readTree(response.getContentAsByteArray());
        assertThat(result.get("success").asBoolean()).isEqualTo(expected < 400);
        return result;
    }

    protected long count(String query, Object... args) {
        return sql.queryForObject(query, Long.class, args);
    }

    protected TransactionTemplate transaction() {
        return new TransactionTemplate(db.getBean(PlatformTransactionManager.class));
    }


    protected static Map<String,Object> fields(Object... entries) {
        var data = new LinkedHashMap<String,Object>();
        for (int i = 0; i < entries.length; i += 2) data.put((String)entries[i], entries[i+1]);
        return data;
    }

    protected Map<String,Object> profileBody() {
        return fields("slug", "fixture-" + UUID.randomUUID(), "fullName", "Example",
                "professionalTitle", "Engineer", "headline", "Before", "emailVisible",false,
                "phoneVisible",false,"availabilityStatus","EMPLOYED","email","private@example.test");
    }

    protected Map<String,Object> settings(String id) {
        return fields("profileId",id,"defaultTheme","LIGHT","navigation",List.of(),"homepage",Map.of(),
                "contactEmail","owner@example.test","contactFormEnabled",true,"seoKeywords",List.of(),
                "rememberSessions",false,"activityNotifications",false,"contactNotifications",true,"maintenanceMode",false);
    }

    protected String createId(String resource, Object request) throws Exception {
        return api(post(ADMIN+resource),request,201).at("/data/id").asString();
    }

    protected JsonNode publishStatus(String resource, String id, long version) throws Exception {
        return api(patch(ADMIN+resource+"/"+id+"/status"),fields("status","PUBLISHED","version",version),200).get("data");
    }

    protected String profile() throws Exception {
        var id = createId("profiles",profileBody());
        publishStatus("profiles",id,0);
        return id;
    }

    protected String publishing(String id) { return ADMIN+"publishing/"+id+"/"; }
    protected String publicUrl(String id) { return "/api/v1/public/portfolio/"+id; }

    protected JsonNode publish(String id) throws Exception {
        return api(post(publishing(id)+"publish"),null,200).get("data");
    }

    protected static byte[] document(boolean pdf) throws Exception {
        var out = new java.io.ByteArrayOutputStream();
        if (pdf) {
            try (var doc = new org.apache.pdfbox.pdmodel.PDDocument()) {
                doc.addPage(new org.apache.pdfbox.pdmodel.PDPage());
                doc.save(out);
            }
        } else {
            javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(16,12,1),"png",out);
        }
        return out.toByteArray();
    }

    protected JsonNode upload(String purpose) throws Exception {
        boolean pdf = purpose.endsWith("PDF");
        var file = new org.springframework.mock.web.MockMultipartFile("file",pdf?"sample.pdf":"sample.png",
                pdf?"application/pdf":"image/png",document(pdf));
        return api(multipart(ADMIN+"media/upload").file(file).param("purpose",purpose).param("altText","example"),null,201).get("data");
    }

    protected JsonNode metadata(String id, long version, String visibility, String state) throws Exception {
        return api(patch(ADMIN+"media/"+id),fields("version",version,"visibility",visibility,
                "status",state,"altText","edited","description","fixture"),200).get("data");
    }


    protected String forgot(String email) throws Exception {
        clearInvocations(mail);
        call(post(AUTH+"/forgot-password"),Map.of("email",email),null,200);
        var value = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(mail).resetUrl(value.capture());
        return value.getValue();
    }

    protected JsonNode recover(String code, String replacement, int expected) throws Exception {
        return call(post(AUTH+"/reset-password"),fields("token",code,"newPassword",replacement),null,expected);
    }

    protected int concurrentStatus(String url, Object data, String jwt) throws Exception {
        var request=post(url).contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsBytes(data));
        if(jwt!=null) request.header("Authorization","Bearer "+jwt);
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    protected static List<Integer> race(Callable<Integer> task) throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        Callable<Integer> request = () -> {
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent request did not start");
            }
            return task.call();
        };
        try {
            var first = executor.submit(request);
            var second = executor.submit(request);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            return List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, JdbcTemplateAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class, FlywayAutoConfiguration.class})
    @Import({JpaAuditingConfig.class, JwtConfig.class, JwtService.class, BusinessSupport.class,
            SnapshotProjection.class, MediaFileValidator.class,
            AdministratorManagementService.class,
            AnalyticsService.class,
            AuditReadService.class,
            AuthService.class,
            ContactService.class,
            MediaFileService.class,
            MediaMetadataService.class,
            PasswordResetService.class,
            PublicSnapshotCacheService.class,
            PublishingService.class,
            ResumeSelectionService.class,
            AchievementServiceImpl.class,
            BlogPostServiceImpl.class,
            BlogTagServiceImpl.class,
            CertificationServiceImpl.class,
            EducationServiceImpl.class,
            EmailTemplateServiceImpl.class,
            ExperienceAchievementServiceImpl.class,
            ExperienceResponsibilityServiceImpl.class,
            ExperienceServiceImpl.class,
            ExperienceTechnologyServiceImpl.class,
            MediaStorageServiceImpl.class,
            ProfileLanguageServiceImpl.class,
            ProfileServiceImpl.class,
            ProjectContributionServiceImpl.class,
            ProjectMediaServiceImpl.class,
            ProjectServiceImpl.class,
            ProjectTechnologyServiceImpl.class,
            ResumeServiceImpl.class,
            SkillGroupServiceImpl.class,
            SkillServiceImpl.class,
            SocialLinkServiceImpl.class,
            WebsiteSettingsServiceImpl.class})
    @EntityScan(basePackageClasses = AdminUser.class)
    @EnableJpaRepositories(basePackageClasses = AdminUserRepository.class)
    @EnableTransactionManagement
    static class Database {
        @Bean EmailService fakeDelivery() { return mock(EmailService.class); }
        @Bean EmailNotifications notifications(EmailService email, EmailTemplateService templates) {
            return spy(new EmailNotifications(email, templates, Runnable::run, "https://frontend.example.test"));
        }
        @Bean RedisTestEnvironment cacheEnvironment(@Value("${portfolio.cache.snapshot.enabled}") boolean enabled) {
            return new RedisTestEnvironment(enabled);
        }
        @Bean StringRedisTemplate redis(RedisTestEnvironment cache) { return cache.template(); }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @Import({SecurityConfig.class, GlobalExceptionHandler.class,
            AdminAchievementController.class,
            AdminAuditController.class,
            AdminBlogPostController.class,
            AdminBlogTagController.class,
            AdminCertificationController.class,
            AdminEducationController.class,
            AdminExperienceAchievementController.class,
            AdminExperienceController.class,
            AdminExperienceResponsibilityController.class,
            AdminExperienceTechnologyController.class,
            AdministratorManagementController.class,
            AdminMediaController.class,
            AdminProfileController.class,
            AdminProfileLanguageController.class,
            AdminProjectContributionController.class,
            AdminProjectController.class,
            AdminProjectMediaController.class,
            AdminProjectTechnologyController.class,
            AdminPublishingController.class,
            AdminResumeController.class,
            AdminResumeSelectionController.class,
            AdminSkillController.class,
            AdminSkillGroupController.class,
            AdminSocialLinkController.class,
            AdminWebsiteSettingsController.class,
            AnalyticsController.class,
            AuthController.class,
            ContactController.class,
            MediaFileController.class,
            PublicPortfolioController.class})
    static class Web {}
}
