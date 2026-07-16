package com.mfoteino.letsplay.auth.api;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
