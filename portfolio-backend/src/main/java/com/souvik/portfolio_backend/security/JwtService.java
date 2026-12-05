package com.souvik.portfolio_backend.security;

import com.souvik.portfolio_backend.model.AdminUser;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
	public static final String ISSUER = "portfolio-backend";
	public static final String AUDIENCE = "portfolio-admin";
	private final JwtEncoder encoder;

	public JwtService(JwtEncoder encoder) {
		this.encoder = encoder;
	}

	public Jwt issue(AdminUser user, UUID family, Instant now, Instant sessionExpiry) {
		Instant expiry = now.plusSeconds(900);
		if (sessionExpiry.isBefore(expiry))
			expiry = sessionExpiry;
		JwtClaimsSet claims = JwtClaimsSet.builder().issuer(ISSUER).audience(List.of(AUDIENCE))
				.subject(user.getId().toString()).id(UUID.randomUUID().toString()).issuedAt(now).notBefore(now)
				.expiresAt(expiry).claim("role", user.getRole().name()).claim("sid", family.toString())
				.claim("token_use", "access").build();
		return encoder
				.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).type("JWT").build(), claims));
	}
}
