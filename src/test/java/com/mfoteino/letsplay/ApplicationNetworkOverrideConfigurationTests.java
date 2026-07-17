package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(properties = "SERVER_ADDRESS=0.0.0.0")
class ApplicationNetworkOverrideConfigurationTests {

	@Autowired
	ApplicationNetworkOverrideConfigurationTests(Environment environment) {
		this.environment = environment;
	}

	private final Environment environment;

	@Test
	void acceptsExplicitOverride() {
		assertThat(environment.getProperty("server.address")).isEqualTo("0.0.0.0");
	}
}
