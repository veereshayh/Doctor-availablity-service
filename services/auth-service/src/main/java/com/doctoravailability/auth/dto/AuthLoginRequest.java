package com.doctoravailability.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthLoginRequest {

	@NotBlank(message = "username is required")
	private String username;

	@NotBlank(message = "password is required")
	@Size(min = 6, max = 100, message = "password must be between 6 and 100 characters")
	private String password;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
