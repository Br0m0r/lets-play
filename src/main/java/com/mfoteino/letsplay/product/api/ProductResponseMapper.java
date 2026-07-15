package com.mfoteino.letsplay.product.api;

import java.util.Objects;

import com.mfoteino.letsplay.product.ProductDocument;

public final class ProductResponseMapper {

	private ProductResponseMapper() {
	}

	public static ProductResponse fromDocument(ProductDocument document) {
		Objects.requireNonNull(document, "document must not be null");
		return new ProductResponse(document.getId(), document.getName(), document.getDescription(), document.getPrice(),
				document.getOwnerId());
	}

}
