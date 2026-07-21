package com.mfoteino.letsplay.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection = "users") //instances of this classs are stored in the "users" collection in MongoDB
public class UserDocument {

	@Id //maps the id field to the MongoDB document's _id field
	private String id;

	private String name;

	@Indexed(name = "uk_users_email", unique = true) // creates a unique index on the email field in the "users" collection, ensuring that no two users can have the same email address
	private String email;

	@Field("password") // maps the passwordHash field to the "password" field in the MongoDB document.It contains the hashed version of the user's password for security purposes.
	private String passwordHash;

	private String role;

	public UserDocument() {  // default constructor required by Spring Data MongoDB
	} 

	public UserDocument(String id, String name, String email, String passwordHash, String role) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.passwordHash = passwordHash;
		this.role = role;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

}
