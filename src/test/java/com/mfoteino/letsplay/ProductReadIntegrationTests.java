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
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.ProductRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProductReadIntegrationTests {

	private final MockMvc mockMvc;
	private final ProductRepository productRepository;

	@Autowired
	ProductReadIntegrationTests(MockMvc mockMvc, ProductRepository productRepository) {
		this.mockMvc = mockMvc;
		this.productRepository = productRepository;
	}

	@BeforeEach
	@AfterEach
	void clearProducts() {
		productRepository.deleteAll();
	}

	@Test
	void anonymousProductListReturnsSafeResponseArray() throws Exception {
		seedProducts();

		mockMvc.perform(get("/products"))
				.andExpect(status().isOk())
				.andExpect(content().contentType("application/json"))
				.andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
				.andExpect(content().string(containsString("product-1")))
				.andExpect(content().string(containsString("user-1")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("ownerId"))));
	}

	@Test
	void anonymousProductReadReturnsOneProduct() throws Exception {
		seedProducts();

		mockMvc.perform(get("/products/product-1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value("product-1"))
				.andExpect(jsonPath("$.name").value("Board Game"))
				.andExpect(jsonPath("$.price").value(20.0))
				.andExpect(jsonPath("$.userId").value("user-1"));
	}

	@Test
	void missingProductReturnsNotFoundProblemDetails() throws Exception {
		mockMvc.perform(get("/products/missing"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.title").value("Product not found"))
				.andExpect(jsonPath("$.detail").value("Product was not found"));
	}

	@Test
	void mongoOperatorLikeProductIdIsBoundAsData() throws Exception {
		mockMvc.perform(get("/products/{id}", "{\"$ne\": null}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Product not found"));
	}

	private void seedProducts() {
		productRepository.save(new ProductDocument("product-1", "Board Game", "A cooperative game", 20.0, "user-1"));
		productRepository.save(new ProductDocument("product-2", "Card Game", "A quick game", 8.5, "user-2"));
	}
}
