package com.mfoteino.letsplay;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class UserReadAuthorizationIntegrationTests {

	private final MockMvc mockMvc;
	private final UserRepository userRepository;
	private final JwtTokenService tokenService;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	UserReadAuthorizationIntegrationTests(
			MockMvc mockMvc,
			UserRepository userRepository,
			JwtTokenService tokenService,
			PasswordEncoder passwordEncoder) {
		this.mockMvc = mockMvc;
		this.userRepository = userRepository;
		this.tokenService = tokenService;
		this.passwordEncoder = passwordEncoder;
	}

	@BeforeEach
	@AfterEach
	void clearUsers() {
		userRepository.deleteAll();
	}

	@Test
	void anonymousUserReadsAreUnauthorized() throws Exception {
		mockMvc.perform(get("/users"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/users/user-1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void onlyAdminCanListUsers() throws Exception {
		seedUsers();

		mockMvc.perform(get("/users").header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/users").header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
				.andExpect(content().string(containsString("user-1")))
				.andExpect(content().string(containsString("admin-1")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("password"))));
	}

	@Test
	void userCanReadSelfAdminCanReadAnyAndOtherUsersAreForbidden() throws Exception {
		seedUsers();

		mockMvc.perform(get("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("user-1"))
				.andExpect(jsonPath("$.password").doesNotExist());

		mockMvc.perform(get("/users/admin-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("user-1"));
	}

	@Test
	void missingUserReturnsNotFoundProblemDetails() throws Exception {
		mockMvc.perform(get("/users/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
				.andExpect(status().isNotFound())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.title").value("User not found"))
				.andExpect(jsonPath("$.detail").value("User was not found"));
	}

	private void seedUsers() {
		String passwordHash = passwordEncoder.encode("seed-password");
		userRepository.save(new UserDocument("user-1", "User One", "user@example.com", passwordHash, "user"));
		userRepository.save(new UserDocument("admin-1", "Admin One", "admin@example.com", passwordHash, "admin"));
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}
}
