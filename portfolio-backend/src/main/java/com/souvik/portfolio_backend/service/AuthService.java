package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.security.*;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService {
    private final AdminUserRepository users;
    private final RefreshTokenRepository tokens;
    private final PasswordResetTokenRepository resets;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final String dummyHash;
    private final EmailNotifications mail;
    public AuthService(AdminUserRepository users, RefreshTokenRepository tokens, PasswordResetTokenRepository resets,
                       PasswordEncoder passwords, JwtService jwt, EmailNotifications mail) {
        this.mail=mail;
        this.users=users; this.tokens=tokens; this.resets=resets; this.passwords=passwords; this.jwt=jwt;
        this.dummyHash=passwords.encode(TokenSecrets.generate());
    }
    // Expected authentication failures must commit counters and reuse revocations.
    @Transactional(noRollbackFor=AuthenticationFailedException.class)
    public TokenResponse login(LoginRequest request) {
        if (!TokenSecrets.validPasswordBytes(request.password())) throw denied();
        var found=users.lockByEmail(request.email().strip().toLowerCase(Locale.ROOT));
        if (found.isEmpty()) { passwords.matches(request.password(),dummyHash); throw denied(); }
        AdminUser user=found.get(); Instant now=Instant.now();
        boolean matches=passwords.matches(request.password(),user.getPasswordHash());
        if (user.getStatus()!=AdminStatus.ACTIVE || (user.getLockedUntil()!=null && user.getLockedUntil().isAfter(now))) throw denied();
        if (user.getLockedUntil()!=null) { user.setLockedUntil(null); user.setFailedLoginAttempts(0); }
        if (!matches) {
            int failures=Math.min(5,user.getFailedLoginAttempts()+1); user.setFailedLoginAttempts(failures);
            if (failures>=5) { user.setLockedUntil(now.plusSeconds(900)); mail.afterCommit(EmailTemplateType.SECURITY_ALERT,user.getEmail(),user.getFullName(),java.util.Map.of("name",user.getFullName()),null); }
            throw denied();
        }
        user.setFailedLoginAttempts(0); user.setLockedUntil(null); user.setLastLoginAt(now);
        return issue(user, UUID.randomUUID(),now,now.plusSeconds(7*24*3600));
    }
    @Transactional(noRollbackFor=AuthenticationFailedException.class)
    public TokenResponse refresh(RefreshRequest request) {
        String hash=TokenSecrets.hash(request.refreshToken());
        // All session mutations lock the account first; lookup owner without loading token entity.
        UUID owner=tokens.findOwnerId(hash).orElseThrow(AuthService::denied);
        AdminUser user=users.lockById(owner).orElseThrow(AuthService::denied);
        RefreshToken old=tokens.findByTokenHash(hash).orElseThrow(AuthService::denied);
        Instant now=Instant.now();
        if (old.getRevokedAt()!=null) {
            if ("ROTATED".equals(old.getRevocationReason())) revokeFamily(old.getFamilyId(),now,"REUSE_DETECTED");
            throw denied();
        }
        if (user.getStatus()!=AdminStatus.ACTIVE || !old.getExpiresAt().isAfter(now)) throw denied();
        revoke(old,now,"ROTATED");
        return issue(user,old.getFamilyId(),now,old.getExpiresAt());
    }
    @Transactional
    public void logout(RefreshRequest request) {
        String hash=TokenSecrets.hash(request.refreshToken());
        tokens.findOwnerId(hash).flatMap(users::lockById).ifPresent(user ->
            tokens.findByTokenHash(hash).ifPresent(token -> revokeFamily(token.getFamilyId(),Instant.now(),"LOGOUT")));
    }
    @Transactional(readOnly=true)
    public AdminResponse me(UUID id) {
        return users.findById(id).filter(u -> u.getStatus()==AdminStatus.ACTIVE).map(AdminResponse::from).orElseThrow(AuthService::denied);
    }
    @Transactional
    public void changePassword(UUID id, ChangePasswordRequest request) {
        AdminUser user=users.lockById(id).orElseThrow(AuthService::denied);
        if (user.getStatus()!=AdminStatus.ACTIVE || !TokenSecrets.validPasswordBytes(request.currentPassword())
                || !passwords.matches(request.currentPassword(),user.getPasswordHash())) throw denied();
        if (!TokenSecrets.validPasswordBytes(request.newPassword()) || request.newPassword().length()<15
                || request.currentPassword().equals(request.newPassword())) throw new BadRequestException();
        Instant now=Instant.now(); user.setPasswordHash(passwords.encode(request.newPassword())); user.setPasswordChangedAt(now);
        user.setFailedLoginAttempts(0); user.setLockedUntil(null);
        tokens.findByAdminUser_IdAndRevokedAtIsNull(id).forEach(t -> revoke(t,now,"PASSWORD_CHANGED"));
        resets.findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(id).forEach(t -> t.setRevokedAt(now));
        mail.afterCommit(EmailTemplateType.PASSWORD_CHANGED,user.getEmail(),user.getFullName(),java.util.Map.of("name",user.getFullName()),null);
    }
    private TokenResponse issue(AdminUser user, UUID family, Instant now, Instant expires) {
        String secret=TokenSecrets.generate(); RefreshToken token=new RefreshToken();
        token.setAdminUser(user); token.setFamilyId(family); token.setTokenHash(TokenSecrets.hash(secret)); token.setExpiresAt(expires);
        tokens.save(token);
        var access=jwt.issue(user,family,now,expires);
        return new TokenResponse("Bearer",access.getTokenValue(),secret,access.getExpiresAt(),expires,AdminResponse.from(user));
    }
    private void revokeFamily(UUID family,Instant now,String reason) {
        tokens.findByFamilyId(family).forEach(t -> revoke(t,now,reason));
    }
    private static void revoke(RefreshToken token,Instant now,String reason) {
        if (token.getRevokedAt()==null) { token.setRevokedAt(now); token.setRevocationReason(reason); }
    }
    private static AuthenticationFailedException denied() { return new AuthenticationFailedException(); }
}
