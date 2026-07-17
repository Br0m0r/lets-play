package com.mfoteino.letsplay.product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductAuthorizationService {

	private final ProductRepository productRepository;

	@Autowired
	public ProductAuthorizationService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public boolean isOwner(String productId, String userId) {
		return productRepository.findById(productId)
				.map(product -> userId.equals(product.getOwnerId()))
				.orElse(false);
	}
}
