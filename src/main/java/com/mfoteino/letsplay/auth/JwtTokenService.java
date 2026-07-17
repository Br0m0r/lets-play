package com.mfoteino.letsplay.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.auth.api.TokenResponse;

@Service
@ConditionalOnBean(JwtEncoder.class)
public class JwtTokenService {

	private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);

	private final JwtEncoder jwtEncoder;
	private final Clock clock;

	@Autowired
	public JwtTokenService(JwtEncoder jwtEncoder, Clock clock) {
		this.jwtEncoder = jwtEncoder;
		this.clock = clock;
	}

	public TokenResponse issue(AuthenticatedUser user) {
		Instant issuedAt = clock.instant();
		Instant expiresAt = issuedAt.plus(TOKEN_LIFETIME);
		var header = JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build();
		var claims = JwtClaimsSet.builder()
				.subject(user.id())
				.claim("role", user.role())
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.build();

		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new TokenResponse(token, "Bearer", TOKEN_LIFETIME.toSeconds());
	}

}
