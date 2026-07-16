package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.auth.api.TokenResponse;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

class JwtTokenServiceTests {

	private static final String TEST_SECRET = "test-only-jwt-secret-0123456789abcdef";
	private static final Instant ISSUED_AT = Instant.parse("2026-07-16T08:00:00Z");

	@Test
	void issuesSignedBearerTokenWithApprovedClaimsAndExpiry() {
		JwtTokenService service = new JwtTokenService(testEncoder(),
				Clock.fixed(ISSUED_AT, ZoneOffset.UTC));

		TokenResponse response = service.issue(new AuthenticatedUser("user-id", "user"));
		Jwt decoded = decoder().decode(response.accessToken());

		assertThat(response.tokenType()).isEqualTo("Bearer");
		assertThat(response.expiresIn()).isEqualTo(900);
		assertThat(decoded.getSubject()).isEqualTo("user-id");
		assertThat(decoded.getClaimAsString("role")).isEqualTo("user");
		assertThat(decoded.getIssuedAt()).isEqualTo(ISSUED_AT);
		assertThat(decoded.getExpiresAt()).isEqualTo(ISSUED_AT.plusSeconds(900));
	}

	private NimbusJwtEncoder testEncoder() {
		var key = new OctetSequenceKey.Builder(TEST_SECRET.getBytes(StandardCharsets.UTF_8))
				.algorithm(JWSAlgorithm.HS256)
				.keyID("test-only")
				.build();
		return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
	}

	private JwtDecoder decoder() {
		SecretKeySpec key = new SecretKeySpec(TEST_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
		var timestampValidator = new JwtTimestampValidator();
		timestampValidator.setClock(Clock.fixed(ISSUED_AT, ZoneOffset.UTC));
		decoder.setJwtValidator(timestampValidator);
		return decoder;
	}

}
