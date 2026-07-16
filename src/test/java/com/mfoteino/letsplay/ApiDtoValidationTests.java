package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.mfoteino.letsplay.product.api.ProductCreateRequest;
import com.mfoteino.letsplay.product.api.ProductUpdateRequest;
import com.mfoteino.letsplay.auth.api.LoginRequest;
import com.mfoteino.letsplay.user.api.UserCreateRequest;
import com.mfoteino.letsplay.user.api.UserUpdateRequest;

class ApiDtoValidationTests {

	private static ValidatorFactory validatorFactory;

	private static Validator validator;

	@BeforeAll
	static void createValidator() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void closeValidatorFactory() {
		validatorFactory.close();
	}

	@Test
	void acceptsValidUserRequests() {
		assertThat(validator.validate(new UserCreateRequest("Alex", "alex@example.com", "password123"))).isEmpty();
		assertThat(validator.validate(new UserUpdateRequest("Alex", "alex@example.com"))).isEmpty();
		assertThat(validator.validate(new LoginRequest("alex@example.com", "password123"))).isEmpty();
	}

	@Test
	void rejectsInvalidUserCreateRequest() {
		var request = new UserCreateRequest(" ", "not-an-email", "short");

		assertThat(invalidProperties(request)).containsExactlyInAnyOrder("name", "email", "password");
	}

	@Test
	void rejectsUserEmailWithSurroundingWhitespace() {
		var request = new UserCreateRequest("Ada Lovelace", " ada@example.com ", "valid-test-password");

		assertThat(invalidProperties(request)).containsExactly("email");
	}

	@Test
	void rejectsIncompleteUserUpdateRequest() {
		var request = new UserUpdateRequest("Alex", null);

		assertThat(invalidProperties(request)).containsExactly("email");
	}

	@Test
	void rejectsInvalidLoginRequest() {
		var request = new LoginRequest("not-an-email", "short");

		assertThat(invalidProperties(request)).containsExactlyInAnyOrder("email", "password");
		assertThat(request.toString()).isEqualTo("LoginRequest[redacted]");
	}

	@Test
	void acceptsValidProductRequests() {
		assertThat(validator.validate(new ProductCreateRequest("Controller", "Wireless controller", 49.99)))
			.isEmpty();
		assertThat(validator.validate(new ProductUpdateRequest("Controller", "Updated description", 44.99)))
			.isEmpty();
	}

	@Test
	void rejectsInvalidProductCreateRequest() {
		var request = new ProductCreateRequest(" ", " ", 0.0);

		assertThat(invalidProperties(request)).containsExactlyInAnyOrder("name", "description", "price");
	}

	@Test
	void rejectsIncompleteProductUpdateRequest() {
		var request = new ProductUpdateRequest("Controller", "Updated description", null);

		assertThat(invalidProperties(request)).containsExactly("price");
	}

	private Set<String> invalidProperties(Object request) {
		return validator.validate(request).stream()
			.map(ConstraintViolation::getPropertyPath)
			.map(Object::toString)
			.collect(Collectors.toSet());
	}

}
