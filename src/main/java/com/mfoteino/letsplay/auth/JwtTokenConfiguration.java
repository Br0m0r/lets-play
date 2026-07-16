package com.mfoteino.letsplay.auth;

import java.nio.charset.StandardCharsets;
import java.time.Clock;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

@Configuration
public class JwtTokenConfiguration {

	private static final int MINIMUM_SECRET_BYTES = 32;

	@Bean
	Clock jwtClock() {
		return Clock.systemUTC();
	}

	@Bean
	@ConditionalOnProperty(name = "jwt.secret")
	JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secret) {
		byte[] secretBytes = validatedSecret(secret);

		var key = new OctetSequenceKey.Builder(secretBytes)
				.algorithm(JWSAlgorithm.HS256)
				.keyID("lets-play-jwt")
				.build();
		return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
	}

	@Bean
	@ConditionalOnProperty(name = "jwt.secret")
	JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
		return NimbusJwtDecoder.withSecretKey(new SecretKeySpec(validatedSecret(secret), "HmacSHA256"))
			.macAlgorithm(MacAlgorithm.HS256)
			.build();
	}

	private byte[] validatedSecret(String secret) {
		byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
		if (secretBytes.length < MINIMUM_SECRET_BYTES) {
			throw new IllegalStateException("JWT_SECRET must contain at least 32 UTF-8 bytes");
		}
		return secretBytes;
	}
}
