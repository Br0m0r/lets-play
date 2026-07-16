package com.mfoteino.letsplay.auth;

import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.auth.api.LoginRequest;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@Service
public class UserAuthenticationService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	public UserAuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public AuthenticatedUser authenticate(LoginRequest request) {
		Objects.requireNonNull(request, "request must not be null");
		String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

		UserDocument user = userRepository.findByEmail(normalizedEmail)
			.orElseThrow(InvalidCredentialsException::new);
		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new InvalidCredentialsException();
		}

		return new AuthenticatedUser(user.getId(), user.getRole());
	}

}
