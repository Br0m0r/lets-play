package com.mfoteino.letsplay.product.api;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.product.ProductService;

import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	@Autowired
	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	@PermitAll
	public List<ProductResponse> list() {
		return productService.findAll();
	}

	@GetMapping("/{id}")
	@PermitAll
	public ProductResponse get(@PathVariable String id) {
		return productService.findById(id);
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('user', 'admin')")
	public ResponseEntity<ProductResponse> create(
			@Valid @RequestBody ProductCreateRequest request,
			Authentication authentication) {
		ProductResponse response = productService.create(request, authentication.getName());
		URI location = URI.create("/products/" + response.id());
		return ResponseEntity.created(location).body(response);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('admin') or @productAuthorizationService.isOwner(#id, authentication.name)")
	public ProductResponse update(@PathVariable String id, @Valid @RequestBody ProductUpdateRequest request) {
		return productService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('admin') or @productAuthorizationService.isOwner(#id, authentication.name)")
	public ResponseEntity<Void> delete(@PathVariable String id) {
		productService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
