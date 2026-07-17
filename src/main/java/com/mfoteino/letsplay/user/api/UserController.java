package com.mfoteino.letsplay.user.api;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.user.UserRegistrationService;
import com.mfoteino.letsplay.user.UserService;

import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserRegistrationService registrationService;
	private final UserService userService;

	@Autowired
	public UserController(UserRegistrationService registrationService, UserService userService) {
		this.registrationService = registrationService;
		this.userService = userService;
	}

	@PostMapping
	@PermitAll
	public ResponseEntity<UserResponse> register(@Valid @RequestBody UserCreateRequest request) {
		UserResponse response = registrationService.register(request);
		URI location = URI.create("/users/" + response.id());

		return ResponseEntity.created(location).body(response);
	}

	@GetMapping
	@PreAuthorize("hasRole('admin')")
	public List<UserResponse> list() {
		return userService.findAll();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('admin') or #id == authentication.name")
	public UserResponse get(@PathVariable String id) {
		return userService.findById(id);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('admin') or #id == authentication.name")
	public UserResponse update(@PathVariable String id, @Valid @RequestBody UserUpdateRequest request) {
		return userService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('admin') or #id == authentication.name")
	public ResponseEntity<Void> delete(@PathVariable String id) {
		userService.delete(id);
		return ResponseEntity.noContent().build();
	}

}
