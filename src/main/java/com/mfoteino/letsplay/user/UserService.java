package com.mfoteino.letsplay.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
