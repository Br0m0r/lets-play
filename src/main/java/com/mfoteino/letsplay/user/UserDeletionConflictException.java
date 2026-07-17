package com.mfoteino.letsplay.user;

public class UserDeletionConflictException extends RuntimeException {

	public UserDeletionConflictException() {
		super("User owns Products and cannot be deleted");
	}
}
