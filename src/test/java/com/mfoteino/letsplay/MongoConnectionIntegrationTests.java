package com.mfoteino.letsplay;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MongoConnectionIntegrationTests {

	private final MongoTemplate mongoTemplate;

	@Autowired
	MongoConnectionIntegrationTests(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Test
	void connectsToMongoDb() {
		Document result = mongoTemplate.executeCommand(new Document("ping", 1));

		assertThat(result.getDouble("ok")).isEqualTo(1.0);
	}

}
