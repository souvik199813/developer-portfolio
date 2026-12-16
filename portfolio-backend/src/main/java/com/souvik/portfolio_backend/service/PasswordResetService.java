package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.exception.BadRequestException;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.security.TokenSecrets;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordResetService {
	private final AdminUserRepository users;
	private final PasswordResetTokenRepository resets;
	private final RefreshTokenRepository sessions;
	private final PasswordEncoder passwords;
	private final EmailNotifications mail;
	private final EntityManager em;

	public PasswordResetService(AdminUserRepository users, PasswordResetTokenRepository resets,
			RefreshTokenRepository sessions, PasswordEncoder passwords, EmailNotifications mail, EntityManager em) {
		this.users = users;
		this.resets = resets;
		this.sessions = sessions;
		this.passwords = passwords;
		this.mail = mail;
		this.em = em;
	}

	@Transactional
	public void forgot(ForgotPasswordRequest request) {
		Instant now = Instant.now();
		String address = request.email().strip().toLowerCase(Locale.ROOT);
		// Shared database limit; no reliance on spoofable forwarded IP headers. Fixed
		// windows.
		if (!allow("forgot-global-hour", now, 3600, 20) || !allow("forgot-global-day", now, 86400, 60)
				|| !allow("forgot-email-" + TokenSecrets.hash(address), now, 900, 1))
			return;
		if (!mail.enabled())
			return;
		var found = users.lockByEmail(address);
		if (found.isEmpty() || found.get().getStatus() != AdminStatus.ACTIVE)
			return;
		AdminUser user = found.get();
		resets.findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(user.getId()).forEach(t -> t.setRevokedAt(now));
		String secret = TokenSecrets.generate();
		var token = new PasswordResetToken();
		token.setAdminUser(user);
		token.setTokenHash(TokenSecrets.hash(secret));
		token.setExpiresAt(now.plusSeconds(900));
		resets.saveAndFlush(token);
		mail.afterCommit(EmailTemplateType.PASSWORD_RESET, user.getEmail(), user.getFullName(),
				Map.of("name", user.getFullName(), "url", mail.resetUrl(secret)), null);
	}

	@Transactional
	public void reset(ResetPasswordRequest r) {
		if (!TokenSecrets.validPasswordBytes(r.newPassword()) || r.newPassword().length() < 15
				|| r.newPassword().isBlank())
			throw new BadRequestException();
		String hash = TokenSecrets.hash(r.token());
		UUID owner = resets.findOwnerId(hash).orElseThrow(BadRequestException::new);
		var user = users.lockById(owner).orElseThrow(BadRequestException::new);
		var token = resets.findByTokenHash(hash).orElseThrow(BadRequestException::new);
		Instant now = Instant.now();
		if (user.getStatus() != AdminStatus.ACTIVE || token.getUsedAt() != null || token.getRevokedAt() != null
				|| !token.getExpiresAt().isAfter(now))
			throw new BadRequestException();
		user.setPasswordHash(passwords.encode(r.newPassword()));
		user.setPasswordChangedAt(now);
		user.setFailedLoginAttempts(0);
		user.setLockedUntil(null);
		token.setUsedAt(now);
		resets.findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(owner).forEach(t -> {
			if (!t.getId().equals(token.getId()))
				t.setRevokedAt(now);
		});
		sessions.findByAdminUser_IdAndRevokedAtIsNull(owner).forEach(t -> {
			t.setRevokedAt(now);
			t.setRevocationReason("PASSWORD_RESET");
		});
		mail.afterCommit(EmailTemplateType.PASSWORD_RESET_SUCCESS, user.getEmail(), user.getFullName(),
				Map.of("name", user.getFullName()), null);
	}

	private boolean allow(String key, Instant now, long window, int max) {
		long start = now.getEpochSecond() / window * window;
		em.createNativeQuery("delete from public.email_rate_limits where expires_epoch < :now")
				.setParameter("now", now.getEpochSecond()).executeUpdate();
		int count = em.createNativeQuery(
				"insert into public.email_rate_limits (bucket,window_start,expires_epoch,requests) values (:key,:start,:end,1) on conflict(bucket,window_start) do update set requests=email_rate_limits.requests+1 where email_rate_limits.requests < :max")
				.setParameter("key", key).setParameter("start", start).setParameter("end", start + window)
				.setParameter("max", max).executeUpdate();
		return count == 1;
	}
}
