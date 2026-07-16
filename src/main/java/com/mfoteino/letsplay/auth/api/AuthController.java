package com.mfoteino.letsplay.auth.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mfoteino.letsplay.auth.JwtTokenService;
import com.mfoteino.letsplay.auth.UserAuthenticationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@ConditionalOnProperty(name = "jwt.secret")
public class AuthController {

	private final UserAuthenticationService authenticationService;
	private final JwtTokenService tokenService;

	@Autowired
	public AuthController(UserAuthenticationService authenticationService, JwtTokenService tokenService) {
		this.authenticationService = authenticationService;
		this.tokenService = tokenService;
	}

	@PostMapping("/login")
	public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
		return ResponseEntity.ok(tokenService.issue(authenticationService.authenticate(request)));
	}

}
