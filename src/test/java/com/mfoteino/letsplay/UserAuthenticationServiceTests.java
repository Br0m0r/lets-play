package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.InvalidCredentialsException;
import com.mfoteino.letsplay.auth.UserAuthenticationService;
import com.mfoteino.letsplay.auth.api.LoginRequest;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserAuthenticationServiceTests {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserAuthenticationService authenticationService;

	@Test
	void authenticatesNormalizedEmailAndReturnsOnlyIdentityData() {
		var user = new UserDocument("user-id", "Ada Lovelace", "ada@example.com", "{bcrypt}stored", "user");
		when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("login-test-password", "{bcrypt}stored")).thenReturn(true);

		AuthenticatedUser authenticated = authenticationService.authenticate(
				new LoginRequest("Ada@Example.COM", "login-test-password"));

		assertThat(authenticated).extracting(AuthenticatedUser::id, AuthenticatedUser::role)
				.containsExactly("user-id", "user");
		verify(userRepository).findByEmail("ada@example.com");
		verify(passwordEncoder).matches(eq("login-test-password"), eq("{bcrypt}stored"));
	}

	@Test
	void unknownEmailAndWrongPasswordUseTheSameSafeFailure() {
		when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
		InvalidCredentialsException unknown = assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate(new LoginRequest("unknown@example.com", "login-test-password")));

		var user = new UserDocument("user-id", "Ada Lovelace", "ada@example.com", "{bcrypt}stored", "user");
		when(userRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("wrong-test-password", "{bcrypt}stored")).thenReturn(false);
		InvalidCredentialsException wrongPassword = assertThrows(InvalidCredentialsException.class,
				() -> authenticationService.authenticate(new LoginRequest("ada@example.com", "wrong-test-password")));

		assertThat(unknown).hasMessage("Invalid credentials").hasNoCause();
		assertThat(wrongPassword).hasMessage("Invalid credentials").hasNoCause();
	}

}
