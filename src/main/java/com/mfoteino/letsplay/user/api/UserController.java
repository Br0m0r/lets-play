package com.mfoteino.letsplay.user.api;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.user.UserRegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserRegistrationService registrationService;

	@Autowired
	public UserController(UserRegistrationService registrationService) {
		this.registrationService = registrationService;
	}

	@PostMapping
	public ResponseEntity<UserResponse> register(@Valid @RequestBody UserCreateRequest request) {
		UserResponse response = registrationService.register(request);
		URI location = URI.create("/users/" + response.id());

		return ResponseEntity.created(location).body(response);
	}

}
