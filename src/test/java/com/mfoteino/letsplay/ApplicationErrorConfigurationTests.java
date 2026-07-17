package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest
class ApplicationErrorConfigurationTests {

	private final Environment environment;

	@Autowired
	ApplicationErrorConfigurationTests(Environment environment) {
		this.environment = environment;
	}

	@Test
	void doesNotExposeUnexpectedErrorDetailsByDefault() {
		assertThat(environment.getProperty("server.error.include-message")).isEqualTo("never");
		assertThat(environment.getProperty("server.error.include-stacktrace")).isEqualTo("never");
		assertThat(environment.getProperty("server.error.include-exception")).isEqualTo("false");
	}

}
