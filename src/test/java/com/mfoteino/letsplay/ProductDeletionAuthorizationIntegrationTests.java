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
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.auth.AuthenticatedUser;
import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.ProductRepository;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
class ProductDeletionAuthorizationIntegrationTests {

	private final MockMvc mockMvc;
	private final ProductRepository productRepository;
	private final JwtTokenService tokenService;

	@Autowired
	ProductDeletionAuthorizationIntegrationTests(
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
	void ownerCanDeleteProductWithoutDeletingOtherProducts() throws Exception {
		seedProducts();

		mockMvc.perform(delete("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
			.andExpect(status().isNoContent());

		org.assertj.core.api.Assertions.assertThat(productRepository.existsById("product-1")).isFalse();
		org.assertj.core.api.Assertions.assertThat(productRepository.existsById("product-2")).isTrue();
	}

	@Test
	void adminCanDeleteAnotherUsersProduct() throws Exception {
		seedProducts();

		mockMvc.perform(delete("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
			.andExpect(status().isNoContent());

		org.assertj.core.api.Assertions.assertThat(productRepository.existsById("product-1")).isFalse();
	}

	@Test
	void nonOwnerIsForbiddenAndProductRemains() throws Exception {
		seedProducts();

		mockMvc.perform(delete("/products/product-1")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-2", "user")))
			.andExpect(status().isForbidden());

		org.assertj.core.api.Assertions.assertThat(productRepository.existsById("product-1")).isTrue();
	}

	@Test
	void anonymousDeleteIsUnauthorized() throws Exception {
		mockMvc.perform(delete("/products/product-1"))
			.andExpect(status().isUnauthorized());
}

	@Test
	void adminDeletingMissingProductReceivesNotFoundProblemDetails() throws Exception {
		mockMvc.perform(delete("/products/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("admin-1", "admin")))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType("application/problem+json"))
			.andExpect(jsonPath("$.title").value("Product not found"))
			.andExpect(jsonPath("$.detail").value("Product was not found"));
	}

	@Test
	void ownerDeletingMissingProductIsForbiddenWithoutExistenceDisclosure() throws Exception {
		mockMvc.perform(delete("/products/missing")
				.header(HttpHeaders.AUTHORIZATION, bearer("user-1", "user")))
			.andExpect(status().isForbidden());
	}

	private void seedProducts() {
		productRepository.save(new ProductDocument("product-1", "Board Game", "A cooperative game", 20.0, "user-1"));
		productRepository.save(new ProductDocument("product-2", "Card Game", "A quick game", 8.5, "user-2"));
	}

	private String bearer(String id, String role) {
		return "Bearer " + tokenService.issue(new AuthenticatedUser(id, role)).accessToken();
	}
}
