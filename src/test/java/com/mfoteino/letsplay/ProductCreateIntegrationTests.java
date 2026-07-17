package com.mfoteino.letsplay;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.product.ProductRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class ProductCreateIntegrationTests {

	private final MockMvc mockMvc;
	private final ProductRepository productRepository;
	private final JwtTokenService tokenService;

	@Autowired
	ProductCreateIntegrationTests(MockMvc mockMvc, ProductRepository productRepository, JwtTokenService tokenService) {
		this.mockMvc = mockMvc;
		this.productRepository = productRepository;
		this.tokenService = tokenService;
	}

	@BeforeEach
	@AfterEach
	void clearProducts() {
		productRepository.deleteAll();
	}

	@Test
	void authenticatedUserCreatesProductWithJwtOwner() throws Exception {
		mockMvc.perform(post("/products")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Board Game\",\"description\":\"A cooperative game\",\"price\":20.0,\"userId\":\"attacker\"}"))
			.andExpect(status().isCreated())
			.andExpect(header().string(HttpHeaders.LOCATION, startsWith("/products/")))
			.andExpect(jsonPath("$.name").value("Board Game"))
			.andExpect(jsonPath("$.userId").value("user-1"));

		var saved = productRepository.findAll();
		org.assertj.core.api.Assertions.assertThat(saved).hasSize(1);
		org.assertj.core.api.Assertions.assertThat(saved.get(0).getOwnerId()).isEqualTo("user-1");
	}

	@Test
	void authenticatedAdminCanCreateProduct() throws Exception {
		mockMvc.perform(post("/products")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Card Game\",\"description\":\"A quick game\",\"price\":8.5}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.userId").value("admin-1"));
	}

	@Test
	void anonymousProductCreateIsUnauthorized() throws Exception {
		mockMvc.perform(post("/products")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Board Game\",\"description\":\"A cooperative game\",\"price\":20.0}"))
			.andExpect(status().isUnauthorized());

		org.assertj.core.api.Assertions.assertThat(productRepository.count()).isZero();
	}

	@Test
	void invalidProductCreateReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/products")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\" \",\"description\":\"\",\"price\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType("application/problem+json"));

		org.assertj.core.api.Assertions.assertThat(productRepository.count()).isZero();
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}
}
