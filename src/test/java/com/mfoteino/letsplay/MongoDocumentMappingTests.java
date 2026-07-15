package com.mfoteino.letsplay;

import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.user.UserDocument;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MongoDocumentMappingTests {

	private final MongoTemplate mongoTemplate;

	@Autowired
	MongoDocumentMappingTests(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Test
	void mapsUserDocumentToUsersCollectionAndExpectedFields() {
		UserDocument user = new UserDocument(
				"user-1",
				"Ada Lovelace",
				"ada@example.com",
				"encoded-value",
				"user");
		Document mapped = new Document();

		mongoTemplate.getConverter().write(user, mapped);

		assertThat(mongoTemplate.getCollectionName(UserDocument.class)).isEqualTo("users");
		assertThat(mapped)
				.containsEntry("_id", "user-1")
				.containsEntry("name", "Ada Lovelace")
				.containsEntry("email", "ada@example.com")
				.containsEntry("password", "encoded-value")
				.containsEntry("role", "user")
				.doesNotContainKey("passwordHash");
	}

	@Test
	void mapsProductDocumentToProductsCollectionAndExpectedFields() {
		ProductDocument product = new ProductDocument(
				"product-1",
				"Chess set",
				"Wooden tournament set",
				49.95,
				"user-1");
		Document mapped = new Document();

		mongoTemplate.getConverter().write(product, mapped);

		assertThat(mongoTemplate.getCollectionName(ProductDocument.class)).isEqualTo("products");
		assertThat(mapped)
				.containsEntry("_id", "product-1")
				.containsEntry("name", "Chess set")
				.containsEntry("description", "Wooden tournament set")
				.containsEntry("price", 49.95)
				.containsEntry("userId", "user-1")
				.doesNotContainKey("ownerId");
	}

}
