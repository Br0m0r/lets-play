package com.mfoteino.letsplay.product;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<ProductDocument, String> {

	List<ProductDocument> findAllByOwnerId(String ownerId);

	boolean existsByOwnerId(String ownerId);

}
