package com.mfoteino.letsplay.product;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException() {
		super("Product was not found");
	}
}
