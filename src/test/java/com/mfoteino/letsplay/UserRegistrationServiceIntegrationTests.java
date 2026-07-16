package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mfoteino.letsplay.user.DuplicateEmailException;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRegistrationService;
import com.mfoteino.letsplay.user.UserRepository;
import com.mfoteino.letsplay.user.api.UserCreateRequest;
import com.mfoteino.letsplay.user.api.UserResponse;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class UserRegistrationServiceIntegrationTests {

	private final UserRegistrationService registrationService;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Autowired
	UserRegistrationServiceIntegrationTests(
			UserRegistrationService registrationService,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.registrationService = registrationService;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@BeforeEach
	@AfterEach
	void clearUsers() {
		userRepository.deleteAll();
	}

	@Test
	void registrationStoresOnlyEncodedPasswordAndReturnsSafeUser(CapturedOutput output) throws Exception {
		String rawPassword = "p5-service-test-password";
		UserResponse response = registrationService.register(
				new UserCreateRequest("Ada Lovelace", "Ada@Example.COM", rawPassword));

		UserDocument stored = userRepository.findById(response.id()).orElseThrow();
		String responseJson = jsonMapper.writeValueAsString(response);

		assertThat(response)
				.extracting(UserResponse::name, UserResponse::email, UserResponse::role)
				.containsExactly("Ada Lovelace", "ada@example.com", "user");
		assertThat(stored.getEmail()).isEqualTo("ada@example.com");
		assertThat(stored.getRole()).isEqualTo("user");
		assertThat(stored.getPasswordHash())
				.startsWith("{bcrypt}")
				.isNotEqualTo(rawPassword)
				.doesNotContain(rawPassword);
		assertThat(passwordEncoder.matches(rawPassword, stored.getPasswordHash())).isTrue();
		assertThat(responseJson)
				.doesNotContainIgnoringCase("password")
				.doesNotContain(rawPassword)
				.doesNotContain(stored.getPasswordHash());
		assertThat(output.getAll())
				.doesNotContain(rawPassword)
				.doesNotContain(stored.getPasswordHash());
	}

	@Test
	void caseVariantsAreRejectedAsTheSameNormalizedEmail() {
		registrationService.register(
				new UserCreateRequest("First user", "Ada@Example.COM", "first-test-password"));

		assertThatThrownBy(() -> registrationService.register(
				new UserCreateRequest("Second user", "ada@example.com", "second-test-password")))
				.isInstanceOf(DuplicateEmailException.class)
				.hasMessage("Email is already registered");
		assertThat(userRepository.count()).isEqualTo(1);
	}

}
