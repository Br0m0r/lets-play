package com.mfoteino.letsplay.product;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.product.api.ProductResponse;
import com.mfoteino.letsplay.product.api.ProductResponseMapper;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	@Autowired
	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public List<ProductResponse> findAll() {
		return productRepository.findAll().stream()
				.map(ProductResponseMapper::fromDocument)
				.toList();
	}

	public ProductResponse findById(String id) {
		return productRepository.findById(id)
				.map(ProductResponseMapper::fromDocument)
				.orElseThrow(ProductNotFoundException::new);
	}
}
