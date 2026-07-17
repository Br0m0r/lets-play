package com.mfoteino.letsplay;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class UserUpdateAuthorizationIntegrationTests {

	private static final String ORIGINAL_HASH = "{bcrypt}existing-password-hash";

	private final MockMvc mockMvc;
	private final UserRepository userRepository;
	private final JwtTokenService tokenService;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	UserUpdateAuthorizationIntegrationTests(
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
	void anonymousUpdateIsUnauthorized() throws Exception {
		mockMvc.perform(put("/users/user-1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validUpdate("Updated User", "updated@example.com")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userCanUpdateSelfWithoutChangingRoleOrPassword() throws Exception {
		seedUsers();

		mockMvc.perform(put("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Updated User","email":"UPDATED@EXAMPLE.COM","role":"admin"}
						"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("user-1"))
				.andExpect(jsonPath("$.name").value("Updated User"))
				.andExpect(jsonPath("$.email").value("updated@example.com"))
				.andExpect(jsonPath("$.role").value("user"))
				.andExpect(jsonPath("$.password").doesNotExist());

		UserDocument updated = userRepository.findById("user-1").orElseThrow();
		org.assertj.core.api.Assertions.assertThat(updated.getRole()).isEqualTo("user");
		org.assertj.core.api.Assertions.assertThat(updated.getPasswordHash()).isEqualTo(ORIGINAL_HASH);
	}

	@Test
	void adminCanUpdateAnyUser() throws Exception {
		seedUsers();

		mockMvc.perform(put("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(validUpdate("Admin Updated", "admin-updated@example.com")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Admin Updated"))
				.andExpect(jsonPath("$.email").value("admin-updated@example.com"));
	}

	@Test
	void otherUserCannotUpdateTheRecord() throws Exception {
		seedUsers();

		mockMvc.perform(put("/users/admin-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(validUpdate("Attempted Update", "attempted@example.com")))
				.andExpect(status().isForbidden());
	}

	@Test
	void duplicateEmailReturnsConflictWithoutChangingTheRecord() throws Exception {
		seedUsers();

		mockMvc.perform(put("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(validUpdate("Still User", "ADMIN@EXAMPLE.COM")))
				.andExpect(status().isConflict())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Registration conflict"))
				.andExpect(jsonPath("$.detail").value("Email is already registered"));

		UserDocument unchanged = userRepository.findById("user-1").orElseThrow();
		org.assertj.core.api.Assertions.assertThat(unchanged.getName()).isEqualTo("User One");
		org.assertj.core.api.Assertions.assertThat(unchanged.getEmail()).isEqualTo("user@example.com");
	}

	@Test
	void invalidUpdateReturnsBadRequestWithoutChangingTheRecord() throws Exception {
		seedUsers();

		mockMvc.perform(put("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"","email":"not-an-email"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Invalid request"))
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.email").exists());

		org.assertj.core.api.Assertions.assertThat(userRepository.findById("user-1").orElseThrow().getName())
				.isEqualTo("User One");
	}

	@Test
	void missingUserReturnsNotFound() throws Exception {
		mockMvc.perform(put("/users/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content(validUpdate("Missing", "missing@example.com")))
				.andExpect(status().isNotFound())
				.andExpect(content().string(containsString("User not found")));
	}

	private void seedUsers() {
		userRepository.save(new UserDocument("user-1", "User One", "user@example.com", ORIGINAL_HASH, "user"));
		userRepository.save(new UserDocument("admin-1", "Admin One", "admin@example.com",
				passwordEncoder.encode("admin-password"), "admin"));
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}

	private String validUpdate(String name, String email) {
		return "{\"name\":\"%s\",\"email\":\"%s\"}".formatted(name, email);
	}
}
