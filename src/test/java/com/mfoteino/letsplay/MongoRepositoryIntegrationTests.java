package com.mfoteino.letsplay;

import com.mfoteino.letsplay.product.ProductDocument;
import com.mfoteino.letsplay.product.ProductRepository;
import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class MongoRepositoryIntegrationTests {

	private final UserRepository userRepository;
	private final ProductRepository productRepository;
	private final MongoTemplate mongoTemplate;

	@Autowired
	MongoRepositoryIntegrationTests(
			UserRepository userRepository,
			ProductRepository productRepository,
			MongoTemplate mongoTemplate) {
		this.userRepository = userRepository;
		this.productRepository = productRepository;
		this.mongoTemplate = mongoTemplate;
	}

	@BeforeEach
	@AfterEach
	void clearCollections() {
		productRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void userRepositoryProvidesCrudAndEmailLookups() {
		UserDocument user = new UserDocument(
				null,
				"Ada Lovelace",
				"ada@example.com",
				"encoded-value",
				"user");

		UserDocument saved = userRepository.save(user);

		assertThat(saved.getId()).isNotBlank();
		assertThat(userRepository.findById(saved.getId()))
				.isPresent()
				.get()
				.extracting(UserDocument::getName)
				.isEqualTo("Ada Lovelace");
		assertThat(userRepository.findByEmail("ada@example.com"))
				.isPresent()
				.get()
				.extracting(UserDocument::getId)
				.isEqualTo(saved.getId());
		assertThat(userRepository.existsByEmail("ada@example.com")).isTrue();

		saved.setName("Augusta Ada King");
		userRepository.save(saved);

		assertThat(userRepository.findById(saved.getId()))
				.isPresent()
				.get()
				.extracting(UserDocument::getName)
				.isEqualTo("Augusta Ada King");

		userRepository.deleteById(saved.getId());

		assertThat(userRepository.existsById(saved.getId())).isFalse();
	}

	@Test
	void productRepositoryProvidesCrudAndOwnerLookup() {
		ProductDocument chessSet = productRepository.save(new ProductDocument(
				null,
				"Chess set",
				"Wooden tournament set",
				49.95,
				"user-1"));
		ProductDocument clock = productRepository.save(new ProductDocument(
				null,
				"Chess clock",
				"Digital tournament clock",
				29.95,
				"user-2"));

		assertThat(productRepository.findAllByOwnerId("user-1"))
				.extracting(ProductDocument::getName)
				.containsExactly("Chess set");

		chessSet.setPrice(44.95);
		productRepository.save(chessSet);

		assertThat(productRepository.findById(chessSet.getId()))
				.isPresent()
				.get()
				.extracting(ProductDocument::getPrice)
				.isEqualTo(44.95);

		productRepository.deleteById(clock.getId());

		assertThat(productRepository.existsById(clock.getId())).isFalse();
	}

	@Test
	void uniqueEmailIndexExistsAndRejectsDuplicates() {
		assertThat(mongoTemplate.indexOps(UserDocument.class).getIndexInfo())
				.anySatisfy(index -> {
					assertThat(index.getName()).isEqualTo("uk_users_email");
					assertThat(index.isUnique()).isTrue();
				});

		userRepository.save(new UserDocument(
				null,
				"First user",
				"duplicate@example.com",
				"first-encoded-value",
				"user"));

		assertThatThrownBy(() -> userRepository.save(new UserDocument(
				null,
				"Second user",
				"duplicate@example.com",
				"second-encoded-value",
				"user")))
				.isInstanceOf(DuplicateKeyException.class);
	}

	@Test
	void derivedEmailQueryTreatsMongoOperatorTextAsData() {
		userRepository.save(new UserDocument(
				null,
				"Ada Lovelace",
				"ada@example.com",
				"encoded-value",
				"user"));
		String operatorLikeText = "{\"$ne\": null}";

		assertThat(userRepository.findByEmail(operatorLikeText)).isEmpty();
		assertThat(userRepository.existsByEmail(operatorLikeText)).isFalse();
		assertThat(userRepository.count()).isEqualTo(1);
	}

}
