package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
class JwtTokenConfigurationIntegrationTests {

	private final JwtTokenService tokenService;

	@Autowired
	JwtTokenConfigurationIntegrationTests(JwtTokenService tokenService) {
		this.tokenService = tokenService;
	}

	@Test
	void createsTheTokenServiceWhenTheApprovedSecretPropertyIsPresent() {
		assertThat(tokenService.issue(new AuthenticatedUser("user-id", "user")).tokenType())
				.isEqualTo("Bearer");
	}

}
