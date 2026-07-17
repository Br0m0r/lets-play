package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.mfoteino.letsplay.user.UserDocument;
import com.mfoteino.letsplay.user.UserRepository;

@SpringBootTest(properties = "logging.level.org.springframework.web.servlet.mvc.method.annotation=DEBUG")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(OutputCaptureExtension.class)
class UserRegistrationControllerIntegrationTests {

	private static final String PASSWORD_SENTINEL = "p5-http-test-password";

	private final MockMvc mockMvc;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Autowired
	UserRegistrationControllerIntegrationTests(
			MockMvc mockMvc,
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.mockMvc = mockMvc;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@BeforeEach
	@AfterEach
	void clearUsers() {
		userRepository.deleteAll();
	}

	@Test
	void registrationReturnsCreatedLocationAndSafeBody(CapturedOutput output) throws Exception {
		var result = mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Ada Lovelace",
						  "email": "Ada@Example.COM",
						  "password": "%s"
						}
						""".formatted(PASSWORD_SENTINEL)))
				.andExpect(status().isCreated())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(header().exists("Location"))
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.name").value("Ada Lovelace"))
				.andExpect(jsonPath("$.email").value("ada@example.com"))
				.andExpect(jsonPath("$.role").value("user"))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andReturn();

		UserDocument stored = userRepository.findByEmail("ada@example.com").orElseThrow();
		String responseBody = result.getResponse().getContentAsString();

		assertThat(result.getResponse().getHeader("Location")).isEqualTo("/users/" + stored.getId());
		assertThat(stored.getPasswordHash())
				.startsWith("{bcrypt}")
				.doesNotContain(PASSWORD_SENTINEL);
		assertThat(passwordEncoder.matches(PASSWORD_SENTINEL, stored.getPasswordHash())).isTrue();
		assertThat(responseBody)
				.doesNotContain(PASSWORD_SENTINEL)
				.doesNotContain(stored.getPasswordHash())
				.doesNotContainIgnoringCase("password");
		assertThat(output.getAll())
				.doesNotContain(PASSWORD_SENTINEL)
				.doesNotContain(stored.getPasswordHash());
	}

	@Test
	void clientSuppliedAdminRoleCannotGrantPrivileges() throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Attempted admin",
						  "email": "admin-attempt@example.com",
						  "password": "valid-test-password",
						  "role": "admin"
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("user"));

		assertThat(userRepository.findByEmail("admin-attempt@example.com"))
				.isPresent()
				.get()
				.extracting(UserDocument::getRole)
				.isEqualTo("user");
	}

	@Test
	void invalidRegistrationReturnsSafeBadRequestWithoutWriting(CapturedOutput output) throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "",
						  "email": "not-an-email",
						  "password": "%s"
						}
						""".formatted(PASSWORD_SENTINEL)))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Invalid request"))
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.email").exists());

		assertThat(userRepository.count()).isZero();
		assertThat(output.getAll()).doesNotContain(PASSWORD_SENTINEL);
	}

	@Test
	void mongoOperatorLikeEmailIsRejectedBeforePersistence() throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Operator text","email":"{\\"$ne\\": null}","password":"operator-test-password"}
						"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.email").exists());

		assertThat(userRepository.count()).isZero();
	}

	@Test
	void malformedRegistrationReturnsSafeBadRequestWithoutWriting() throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"Ada\", \"email\":"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Malformed request"))
				.andExpect(jsonPath("$.detail").value("Request body is malformed or unreadable"));

		assertThat(userRepository.count()).isZero();
	}

	@Test
	void duplicateRegistrationReturnsSafeConflict(CapturedOutput output) throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validRegistration("Ada@Example.COM", "first-test-password")))
				.andExpect(status().isCreated());

		UserDocument stored = userRepository.findByEmail("ada@example.com").orElseThrow();
		String duplicatePassword = "duplicate-test-password";
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(validRegistration("ada@example.com", duplicatePassword)))
				.andExpect(status().isConflict())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.type").value("about:blank"))
				.andExpect(jsonPath("$.title").value("Registration conflict"))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.detail").value("Email is already registered"))
				.andExpect(jsonPath("$.instance").value("/users"));

		assertThat(userRepository.count()).isEqualTo(1);
		assertThat(output.getAll())
				.doesNotContain(duplicatePassword)
				.doesNotContain(stored.getPasswordHash());
	}

	private String validRegistration(String email, String password) {
		return """
				{
				  "name": "Ada Lovelace",
				  "email": "%s",
				  "password": "%s"
				}
				""".formatted(email, password);
	}

}
