package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import com.mfoteino.letsplay.product.api.ProductResponse;
import com.mfoteino.letsplay.user.api.UserResponse;

class ApiResponseSerializationTests {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void userResponseCannotSerializePasswordData() {
		var response = new UserResponse("user-1", "Alex", "alex@example.com", "user");

		assertThat(jsonMapper.writeValueAsString(response))
			.isEqualTo("{\"id\":\"user-1\",\"name\":\"Alex\",\"email\":\"alex@example.com\",\"role\":\"user\"}")
			.doesNotContainIgnoringCase("password");
	}

	@Test
	void productResponseUsesThePublicUserIdName() {
		var response = new ProductResponse("product-1", "Controller", "Wireless controller", 49.99, "user-1");

		assertThat(jsonMapper.writeValueAsString(response))
			.contains("\"userId\":\"user-1\"")
			.doesNotContain("ownerId");
	}

}
