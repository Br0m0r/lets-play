package com.mfoteino.letsplay.product.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductCreateRequest(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Size(max = 2000) String description,
		@NotNull @Positive Double price) {
}
