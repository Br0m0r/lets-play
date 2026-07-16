package com.mfoteino.letsplay;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
@Import(AuthorizationIntegrationTests.AuthorizationProbeConfiguration.class)
class AuthorizationIntegrationTests {

	private final MockMvc mockMvc;
	private final JwtTokenService tokenService;

	@Autowired
	AuthorizationIntegrationTests(MockMvc mockMvc, JwtTokenService tokenService) {
		this.mockMvc = mockMvc;
		this.tokenService = tokenService;
	}

	@Test
	void anonymousProductReadIsAllowed() throws Exception {
		mockMvc.perform(get("/products"))
				.andExpect(status().isOk())
				.andExpect(content().string("products"));
	}

	@Test
	void missingTokenIsUnauthorized() throws Exception {
		mockMvc.perform(get("/test/authorization/user"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void userRoleCanAccessUserButNotAdmin() throws Exception {
		String token = token("user-1", "user");

		mockMvc.perform(get("/test/authorization/user").header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isOk())
				.andExpect(content().string("user"));
		mockMvc.perform(get("/test/authorization/admin").header(HttpHeaders.AUTHORIZATION, bearer(token)))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminRoleCanAccessAdmin() throws Exception {
		mockMvc.perform(get("/test/authorization/admin")
				.header(HttpHeaders.AUTHORIZATION, bearer(token("admin-1", "admin"))))
				.andExpect(status().isOk())
				.andExpect(content().string("admin"));
	}

	@Test
	void ownershipAllowsOwnerRejectsOtherUserAndAllowsAdmin() throws Exception {
		String userToken = bearer(token("user-1", "user"));
		mockMvc.perform(get("/test/authorization/owned/user-1").header(HttpHeaders.AUTHORIZATION, userToken))
				.andExpect(status().isOk());
		mockMvc.perform(get("/test/authorization/owned/user-2").header(HttpHeaders.AUTHORIZATION, userToken))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/test/authorization/owned/user-2")
				.header(HttpHeaders.AUTHORIZATION, bearer(token("admin-1", "admin"))))
				.andExpect(status().isOk());
	}

	private String token(String id, String role) {
		return tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class AuthorizationProbeConfiguration {

		@Bean
		AuthorizationProbeController authorizationProbeController() {
			return new AuthorizationProbeController();
		}
	}

	@RestController
	static class AuthorizationProbeController {

		@GetMapping("/products")
		String products() {
			return "products";
		}

		@GetMapping("/test/authorization/user")
		@PreAuthorize("hasRole('user')")
		String user() {
			return "user";
		}

		@GetMapping("/test/authorization/admin")
		@PreAuthorize("hasRole('admin')")
		String admin() {
			return "admin";
		}

		@GetMapping("/test/authorization/owned/{id}")
		@PostAuthorize("hasRole('admin') or returnObject == authentication.name")
		String owned(@PathVariable String id) {
			return id;
		}
	}
}
