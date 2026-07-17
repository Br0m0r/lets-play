package com.mfoteino.letsplay;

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
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.ProductRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class ProductUpdateAuthorizationIntegrationTests {

	private final MockMvc mockMvc;
	private final ProductRepository productRepository;
	private final JwtTokenService tokenService;

	@Autowired
	ProductUpdateAuthorizationIntegrationTests(
			MockMvc mockMvc,
			ProductRepository productRepository,
			JwtTokenService tokenService) {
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
	void ownerCanUpdateWritableFieldsWithoutChangingOwnership() throws Exception {
		seedProducts();

		mockMvc.perform(put("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Updated Game\",\"description\":\"Updated description\",\"price\":25.0,\"userId\":\"attacker\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Updated Game"))
			.andExpect(jsonPath("$.description").value("Updated description"))
			.andExpect(jsonPath("$.price").value(25.0))
			.andExpect(jsonPath("$.userId").value("user-1"));

		org.assertj.core.api.Assertions.assertThat(productRepository.findById("product-1").orElseThrow().getOwnerId())
				.isEqualTo("user-1");
	}

	@Test
	void adminCanUpdateAnotherUsersProduct() throws Exception {
		seedProducts();

		mockMvc.perform(put("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Admin Game\",\"description\":\"Admin description\",\"price\":30.0}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Admin Game"))
			.andExpect(jsonPath("$.userId").value("user-1"));
	}

	@Test
	void nonOwnerIsForbiddenAndProductIsUnchanged() throws Exception {
		seedProducts();

		mockMvc.perform(put("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-2", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Attempted Game\",\"description\":\"Attempted description\",\"price\":99.0}"))
			.andExpect(status().isForbidden());

		org.assertj.core.api.Assertions.assertThat(productRepository.findById("product-1").orElseThrow().getName())
				.isEqualTo("Board Game");
	}

	@Test
	void anonymousUpdateIsUnauthorized() throws Exception {
		mockMvc.perform(put("/products/product-1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Attempted Game\",\"description\":\"Attempted description\",\"price\":99.0}"))
			.andExpect(status().isUnauthorized());
	}

	@Test
	void invalidOwnerUpdateReturnsBadRequestWithoutMutation() throws Exception {
		seedProducts();

		mockMvc.perform(put("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\" \",\"description\":\"\",\"price\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType("application/problem+json"));

		org.assertj.core.api.Assertions.assertThat(productRepository.findById("product-1").orElseThrow().getName())
				.isEqualTo("Board Game");
	}

	@Test
	void adminUpdatingMissingProductReceivesNotFoundProblemDetails() throws Exception {
		mockMvc.perform(put("/products/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin"))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Missing Game\",\"description\":\"Missing description\",\"price\":10.0}"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType("application/problem+json"))
			.andExpect(jsonPath("$.title").value("Product not found"))
			.andExpect(jsonPath("$.detail").value("Product was not found"));
	}

	private void seedProducts() {
		productRepository.save(new ProductDocument("product-1", "Board Game", "A cooperative game", 20.0, "user-1"));
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}
}
