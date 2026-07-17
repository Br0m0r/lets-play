package com.mfoteino.letsplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.user.api.UserCreateRequest;

@SpringBootTest(properties = "logging.level.org.springframework.web.servlet.mvc.method.annotation=DEBUG")
@AutoConfigureMockMvc(addFilters = false, print = MockMvcPrint.NONE)
@Import(ApiErrorHandlingTests.ValidationTestController.class)
@ExtendWith(OutputCaptureExtension.class)
class ApiErrorHandlingTests {

	private static final String PASSWORD_SENTINEL = "p4x!";

	private final MockMvc mockMvc;

	@Autowired
	ApiErrorHandlingTests(MockMvc mockMvc) {
		this.mockMvc = mockMvc;
	}

	@Test
	void invalidRequestReturnsProblemDetailsWithFieldErrorsWithoutLoggingPassword(CapturedOutput output) throws Exception {
		mockMvc.perform(post("/test/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "name": "Alex",
						  "email": "not-an-email",
						  "password": "%s"
						}
						""".formatted(PASSWORD_SENTINEL)))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(content().string(not(containsString(PASSWORD_SENTINEL))))
			.andExpect(jsonPath("$.type").value("about:blank"))
			.andExpect(jsonPath("$.title").value("Invalid request"))
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.detail").value("Request validation failed"))
			.andExpect(jsonPath("$.instance").value("/test/users"))
			.andExpect(jsonPath("$.errors.email").exists())
			.andExpect(jsonPath("$.errors.password").exists());

		assertThat(output.getAll()).doesNotContain(PASSWORD_SENTINEL);
	}

	@Test
	void malformedJsonReturnsSafeProblemDetails() throws Exception {
		mockMvc.perform(post("/test/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.type").value("about:blank"))
			.andExpect(jsonPath("$.title").value("Malformed request"))
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.detail").value("Request body is malformed or unreadable"))
			.andExpect(jsonPath("$.instance").value("/test/users"))
			.andExpect(jsonPath("$.errors").doesNotExist());
	}

	@RestController
	static class ValidationTestController {

		@PostMapping("/test/users")
		void validate(@Valid @RequestBody UserCreateRequest request) {
		}

	}

}
