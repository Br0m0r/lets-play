package com.mfoteino.letsplay.user.api;

import java.util.Objects;

import com.mfoteino.letsplay.user.UserDocument;

public final class UserResponseMapper {

	private UserResponseMapper() {
	}

	public static UserResponse fromDocument(UserDocument document) {
		Objects.requireNonNull(document, "document must not be null");
		return new UserResponse(document.getId(), document.getName(), document.getEmail(), document.getRole());
	}

}
