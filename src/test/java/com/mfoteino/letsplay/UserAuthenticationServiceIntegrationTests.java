package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.InvalidCredentialsException;
import com.mfoteino.letsplay.auth.UserAuthenticationService;
import com.mfoteino.letsplay.auth.api.LoginRequest;
import com.mfoteino.letsplay.user.UserRegistrationService;
import com.mfoteino.letsplay.user.UserRepository;
import com.mfoteino.letsplay.user.api.UserCreateRequest;

@SpringBootTest
class UserAuthenticationServiceIntegrationTests {

	private final UserAuthenticationService authenticationService;
	private final UserRegistrationService registrationService;
	private final UserRepository userRepository;

	@Autowired
	UserAuthenticationServiceIntegrationTests(
			UserAuthenticationService authenticationService,
			UserRegistrationService registrationService,
			UserRepository userRepository) {
		this.authenticationService = authenticationService;
		this.registrationService = registrationService;
		this.userRepository = userRepository;
	}

	@BeforeEach
	@AfterEach
	void clearUsers() {
		userRepository.deleteAll();
	}

	@Test
	void authenticatesARegisteredUserThroughRealMongo() {
		var registered = registrationService.register(
				new UserCreateRequest("Ada Lovelace", "Ada@Example.COM", "login-test-password"));

		AuthenticatedUser authenticated = authenticationService.authenticate(
				new LoginRequest("ADA@example.com", "login-test-password"));

		assertThat(authenticated).extracting(AuthenticatedUser::id, AuthenticatedUser::role)
				.containsExactly(registered.id(), "user");
	}

	@Test
	void rejectsWrongPasswordAndUnknownEmailWithTheSameSafeFailure() {
		registrationService.register(
				new UserCreateRequest("Ada Lovelace", "ada@example.com", "login-test-password"));

		InvalidCredentialsException wrongPassword = assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate(new LoginRequest("ada@example.com", "wrong-test-password")));
		InvalidCredentialsException unknownEmail = assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate(new LoginRequest("unknown@example.com", "login-test-password")));

		assertThat(wrongPassword).hasMessage("Invalid credentials").hasNoCause();
		assertThat(unknownEmail).hasMessage("Invalid credentials").hasNoCause();
	}

}
