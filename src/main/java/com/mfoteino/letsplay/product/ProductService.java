package com.mfoteino.letsplay.product;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mfoteino.letsplay.product.api.ProductCreateRequest;
import com.mfoteino.letsplay.product.api.ProductResponse;
import com.mfoteino.letsplay.product.api.ProductResponseMapper;
import com.mfoteino.letsplay.product.api.ProductUpdateRequest;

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

	public ProductResponse create(ProductCreateRequest request, String ownerId) {
		Objects.requireNonNull(request, "request must not be null");
		Objects.requireNonNull(ownerId, "ownerId must not be null");

		var product = new ProductDocument(null, request.name(), request.description(), request.price(), ownerId);
		return ProductResponseMapper.fromDocument(productRepository.save(product));
	}

	public ProductResponse update(String id, ProductUpdateRequest request) {
		Objects.requireNonNull(request, "request must not be null");
		ProductDocument product = productRepository.findById(id).orElseThrow(ProductNotFoundException::new);

		product.setName(request.name());
		product.setDescription(request.description());
		product.setPrice(request.price());
		return ProductResponseMapper.fromDocument(productRepository.save(product));
	}

	public void delete(String id) {
		productRepository.findById(id).orElseThrow(ProductNotFoundException::new);
		productRepository.deleteById(id);
	}
}
