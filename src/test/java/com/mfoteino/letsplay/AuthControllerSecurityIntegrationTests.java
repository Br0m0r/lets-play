package com.mfoteino.letsplay;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import com.mfoteino.letsplay.user.UserRegistrationService;
import com.mfoteino.letsplay.user.UserRepository;
import com.mfoteino.letsplay.user.api.UserCreateRequest;

@SpringBootTest(properties = "jwt.secret=test-only-jwt-secret-0123456789abcdef")
@AutoConfigureMockMvc
@Import(AuthControllerSecurityIntegrationTests.ProtectedProbeConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class AuthControllerSecurityIntegrationTests {

	private static final String PASSWORD = "login-http-test-password";

	private final MockMvc mockMvc;
	private final UserRegistrationService registrationService;
	private final UserRepository userRepository;
	private final JwtEncoder jwtEncoder;

	@Autowired
	AuthControllerSecurityIntegrationTests(
			MockMvc mockMvc,
			UserRegistrationService registrationService,
			UserRepository userRepository,
			JwtEncoder jwtEncoder) {
		this.mockMvc = mockMvc;
		this.registrationService = registrationService;
		this.userRepository = userRepository;
		this.jwtEncoder = jwtEncoder;
	}

	@BeforeEach
	@AfterEach
	void clearUsers() {
		userRepository.deleteAll();
	}

	@Test
	void loginReturnsTheIssuedBearerTokenAndDoesNotLogIt(CapturedOutput output) throws Exception {
		registrationService.register(new UserCreateRequest("Ada Lovelace", "ada@example.com", PASSWORD));

		MvcResult result = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"ADA@EXAMPLE.COM","password":"%s"}
						""".formatted(PASSWORD)))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(header().string("X-Content-Type-Options", "nosniff"))
				.andExpect(header().string("X-Frame-Options", "DENY"))
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(900))
				.andReturn();

		assertThat(output.getAll()).doesNotContain(accessToken(result));
	}

	@Test
	void invalidCredentialsReturnOneSafeUnauthorizedResponse() throws Exception {
		registrationService.register(new UserCreateRequest("Ada Lovelace", "ada@example.com", PASSWORD));

		var wrongPassword = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"ada@example.com","password":"wrong-password"}
						"""))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Authentication failed"))
				.andExpect(jsonPath("$.detail").value("Invalid email or password"))
				.andReturn();

		var unknownEmail = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"unknown@example.com","password":"wrong-password"}
						"""))
				.andExpect(status().isUnauthorized())
				.andReturn();

		org.assertj.core.api.Assertions.assertThat(unknownEmail.getResponse().getContentAsString())
				.isEqualTo(wrongPassword.getResponse().getContentAsString())
				.doesNotContain(PASSWORD);
	}

	@Test
	void malformedOrInvalidLoginInputReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"not-an-email\",\"password\":\"short\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.title").value("Invalid request"));

		mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"ada@example.com\","))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Malformed request"));
	}

	@Test
	void bearerFilterRejectsMissingMalformedAndExpiredTokens() throws Exception {
		mockMvc.perform(get("/test/protected"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/test/protected")
				.header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(get("/test/protected")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken()))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void registrationRemainsPublicWhenSecurityIsEnabled() throws Exception {
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Ada Lovelace","email":"ada@example.com","password":"%s"}
						""".formatted(PASSWORD)))
				.andExpect(status().isCreated());
	}

	@Test
	void bearerFilterAcceptsAValidIssuedToken() throws Exception {
		registrationService.register(new UserCreateRequest("Ada Lovelace", "ada@example.com", PASSWORD));
		var login = mockMvc.perform(post("/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"ada@example.com","password":"%s"}
						""".formatted(PASSWORD)))
				.andExpect(status().isOk())
				.andReturn();

		String token = accessToken(login);

		mockMvc.perform(get("/test/protected")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(content().string("protected"));
	}

	private String accessToken(MvcResult login) throws Exception {
		var matcher = Pattern.compile("\\\"accessToken\\\":\\\"([^\\\"]+)\\\"")
				.matcher(login.getResponse().getContentAsString());
		if (!matcher.find()) {
			throw new AssertionError("login response did not contain an access token");
		}
		return matcher.group(1);
	}

	private String expiredToken() {
		Instant expiredAt = Instant.now().minusSeconds(60);
		var header = JwsHeader.with(MacAlgorithm.HS256).build();
		var claims = JwtClaimsSet.builder()
				.subject("expired-user")
				.claim("role", "user")
				.issuedAt(expiredAt.minusSeconds(60))
				.expiresAt(expiredAt)
				.build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class ProtectedProbeConfiguration {

		@Bean
		ProtectedProbeController protectedProbeController() {
			return new ProtectedProbeController();
		}
	}

	@RestController
	static class ProtectedProbeController {

		@GetMapping("/test/protected")
		String protectedResource() {
			return "protected";
		}
	}

}
