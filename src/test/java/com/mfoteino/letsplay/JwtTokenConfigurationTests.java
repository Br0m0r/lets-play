package com.mfoteino.letsplay.auth;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class JwtTokenConfigurationTests {

	@Test
	void rejectsASecretShorterThanTheApprovedMinimum() {
		assertThatThrownBy(() -> new JwtTokenConfiguration().jwtEncoder("too-short"))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("JWT_SECRET must contain at least 32 UTF-8 bytes")
				.hasNoCause();
	}

}
