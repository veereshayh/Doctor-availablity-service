package com.doctoravailability.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthLoginRequest {

	@NotBlank(message = "username is required")
	private String username;

	@NotBlank(message = "password is required")
	private String password;
}
