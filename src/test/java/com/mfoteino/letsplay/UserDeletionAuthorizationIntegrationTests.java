package com.mfoteino.letsplay;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.ProductRepository;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class UserDeletionAuthorizationIntegrationTests {

	private final MockMvc mockMvc;
	private final UserRepository userRepository;
	private final ProductRepository productRepository;
	private final JwtTokenService tokenService;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	UserDeletionAuthorizationIntegrationTests(
			MockMvc mockMvc,
			UserRepository userRepository,
			ProductRepository productRepository,
			JwtTokenService tokenService,
			PasswordEncoder passwordEncoder) {
		this.mockMvc = mockMvc;
		this.userRepository = userRepository;
		this.productRepository = productRepository;
		this.tokenService = tokenService;
		this.passwordEncoder = passwordEncoder;
	}

	@BeforeEach
	@AfterEach
	void clearData() {
		productRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void anonymousDeleteIsUnauthorized() throws Exception {
		mockMvc.perform(delete("/users/user-1"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userCanDeleteSelfWhenNoProductsExist() throws Exception {
		seedUsers();

		mockMvc.perform(delete("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		org.assertj.core.api.Assertions.assertThat(userRepository.existsById("user-1")).isFalse();
	}

	@Test
	void adminCanDeleteAnyUserWhenNoProductsExist() throws Exception {
		seedUsers();

		mockMvc.perform(delete("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
				.andExpect(status().isNoContent());

		org.assertj.core.api.Assertions.assertThat(userRepository.existsById("user-1")).isFalse();
	}

	@Test
	void otherUserCannotDeleteTheRecord() throws Exception {
		seedUsers();

		mockMvc.perform(delete("/users/admin-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isForbidden());
	}

	@Test
	void ownedProductsBlockDeletionWithoutRemovingEitherRecord() throws Exception {
		seedUsers();
		productRepository.save(new ProductDocument("product-1", "Board Game", "Owned product", 20.0, "user-1"));

		mockMvc.perform(delete("/users/user-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
				.andExpect(status().isConflict())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.title").value("User deletion conflict"))
				.andExpect(jsonPath("$.detail").value("User owns Products and cannot be deleted"));

		org.assertj.core.api.Assertions.assertThat(userRepository.existsById("user-1")).isTrue();
		org.assertj.core.api.Assertions.assertThat(productRepository.existsById("product-1")).isTrue();
	}

	@Test
	void missingUserReturnsNotFound() throws Exception {
		mockMvc.perform(delete("/users/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("User not found"));
	}

	private void seedUsers() {
		String hash = passwordEncoder.encode("seed-password");
		userRepository.save(new UserDocument("user-1", "User One", "user@example.com", hash, "user"));
		userRepository.save(new UserDocument("admin-1", "Admin One", "admin@example.com", hash, "admin"));
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}
}
