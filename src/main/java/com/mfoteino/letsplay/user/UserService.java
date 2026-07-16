package com.mfoteino.letsplay.user;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.user.api.UserUpdateRequest;
import com.mfoteino.letsplay.user.api.UserResponse;
import com.mfoteino.letsplay.user.api.UserResponseMapper;

@Service
public class UserService {

	private final UserRepository userRepository;

	@Autowired
	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<UserResponse> findAll() {
		return userRepository.findAll().stream()
				.map(UserResponseMapper::fromDocument)
				.toList();
	}

	public UserResponse findById(String id) {
		return userRepository.findById(id)
				.map(UserResponseMapper::fromDocument)
				.orElseThrow(UserNotFoundException::new);
	}

	public UserResponse update(String id, UserUpdateRequest request) {
		Objects.requireNonNull(request, "request must not be null");
		UserDocument user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
		String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

		userRepository.findByEmail(normalizedEmail)
				.filter(existing -> !id.equals(existing.getId()))
				.ifPresent(existing -> {
					throw new DuplicateEmailException();
				});

		user.setName(request.name());
		user.setEmail(normalizedEmail);
		try {
			return UserResponseMapper.fromDocument(userRepository.save(user));
		} catch (DuplicateKeyException exception) {
			throw new DuplicateEmailException();
		}
	}
}
