package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class PasswordEncoderTests {

	private final PasswordEncoder passwordEncoder;

	@Autowired
	PasswordEncoderTests(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	@Test
	void encodesWithBcryptSaltAndMatchesWithoutDecrypting() {
		String rawPassword = "p5-encoder-test-password";

		String firstEncoding = passwordEncoder.encode(rawPassword);
		String secondEncoding = passwordEncoder.encode(rawPassword);

		assertThat(firstEncoding)
				.startsWith("{bcrypt}")
				.isNotEqualTo(rawPassword)
				.doesNotContain(rawPassword);
		assertThat(secondEncoding)
				.startsWith("{bcrypt}")
				.isNotEqualTo(firstEncoding);
		assertThat(passwordEncoder.matches(rawPassword, firstEncoding)).isTrue();
		assertThat(passwordEncoder.matches("incorrect-password", firstEncoding)).isFalse();
	}

}
