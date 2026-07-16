package com.mfoteino.letsplay.user;

import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.user.api.UserCreateRequest;
import com.mfoteino.letsplay.user.api.UserResponse;
import com.mfoteino.letsplay.user.api.UserResponseMapper;

@Service
public class UserRegistrationService {

	private static final String REGISTERED_USER_ROLE = "user";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	public UserRegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public UserResponse register(UserCreateRequest request) {
		Objects.requireNonNull(request, "request must not be null");
		String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new DuplicateEmailException();
		}

		String passwordHash = passwordEncoder.encode(request.password());
		var user = new UserDocument(
				null,
				request.name(),
				normalizedEmail,
				passwordHash,
				REGISTERED_USER_ROLE);

		try {
			return UserResponseMapper.fromDocument(userRepository.save(user));
		} catch (DuplicateKeyException exception) {
			throw new DuplicateEmailException();
		}
	}

}
