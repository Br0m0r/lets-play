package com.mfoteino.letsplay.user;

public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException() {
		super("User was not found");
	}
}
