package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.api.ProductResponse;
import com.mfoteino.letsplay.product.api.ProductResponseMapper;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.api.UserResponse;
import com.mfoteino.letsplay.user.api.UserResponseMapper;

class ApiResponseMapperTests {

	private static final String PASSWORD_HASH_SENTINEL = "encoded-password-must-not-leak";

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void mapsUserDocumentWithoutPasswordHash() {
		var document = new UserDocument("user-1", "Alex", "alex@example.com", PASSWORD_HASH_SENTINEL, "user");

		UserResponse response = UserResponseMapper.fromDocument(document);

		assertThat(response).isEqualTo(new UserResponse("user-1", "Alex", "alex@example.com", "user"));
		assertThat(jsonMapper.writeValueAsString(response))
			.doesNotContain(PASSWORD_HASH_SENTINEL)
			.doesNotContainIgnoringCase("password");
	}

	@Test
	void mapsProductOwnerIdToPublicUserId() {
		var document = new ProductDocument("product-1", "Controller", "Wireless controller", 49.99, "user-1");

		ProductResponse response = ProductResponseMapper.fromDocument(document);

		assertThat(response)
			.isEqualTo(new ProductResponse("product-1", "Controller", "Wireless controller", 49.99, "user-1"));
	}

}
