package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.security.TokenSecrets;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdministratorManagementService {
    private final AdminUserRepository users;private final RefreshTokenRepository tokens;private final PasswordResetTokenRepository resets;
    private final PasswordEncoder encoder;private final BusinessSupport support;private final EmailNotifications mail;
    public AdministratorManagementService(AdminUserRepository users,RefreshTokenRepository tokens,PasswordResetTokenRepository resets,PasswordEncoder encoder,BusinessSupport support,EmailNotifications mail){this.mail=mail;this.users=users;this.tokens=tokens;this.resets=resets;this.encoder=encoder;this.support=support;}
    @Transactional(readOnly=true) public PageResponse<AdministratorManagementResponse> list(int page,int size){return PageResponse.from(users.findAll(BusinessSupport.page(page,size,"id")).map(AdministratorManagementResponse::from));}
    private AdminUser superAdmin(){var actor=support.actor();if(actor.getRole()!=AdminRole.SUPER_ADMIN || actor.getStatus()!=AdminStatus.ACTIVE)throw new AuthenticationFailedException();return actor;}
    @Transactional public AdministratorManagementResponse create(AdministratorCreateRequest r){
        support.lock();superAdmin();String email=support.email(r.email());if(users.existsByEmail(email))throw new ConflictException();
        if(!TokenSecrets.validPasswordBytes(r.password()) || r.password().isBlank() || r.password().length()<15)throw new BadRequestException();
        AdminUser e=new AdminUser();e.setFullName(support.text(r.fullName()));e.setEmail(email);e.setPasswordHash(encoder.encode(r.password()));e.setRole(r.role());e.setStatus(AdminStatus.ACTIVE);e.setPasswordChangedAt(Instant.now());
        e=users.saveAndFlush(e);support.audit("CREATE","AdminUser",e.getId());mail.afterCommit(EmailTemplateType.ADMINISTRATOR_INVITATION,e.getEmail(),e.getFullName(),java.util.Map.of("name",e.getFullName(),"url",mail.forgotUrl()),null);return AdministratorManagementResponse.from(e);
    }
    @Transactional public AdministratorManagementResponse access(UUID id,AdministratorAccessRequest r){
        support.lock();AdminUser actor=superAdmin();if(actor.getId().equals(id))throw new BadRequestException(); // current super-admin cannot remove their own access
        AdminUser e=users.lockById(id).orElseThrow(ResourceNotFoundException::new);BusinessSupport.version(e,r.version());
        if(e.getRole()!=r.role() || e.getStatus()!=r.status()){
            e.setRole(r.role());e.setStatus(r.status());Instant now=Instant.now();
            tokens.findByAdminUser_IdAndRevokedAtIsNull(id).forEach(t->{t.setRevokedAt(now);t.setRevocationReason("ADMIN_ACCESS_CHANGED");});
            resets.findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(id).forEach(t->t.setRevokedAt(now));
        }
        e=users.saveAndFlush(e);support.audit("ACCESS_UPDATE","AdminUser",id);return AdministratorManagementResponse.from(e);
    }
}
