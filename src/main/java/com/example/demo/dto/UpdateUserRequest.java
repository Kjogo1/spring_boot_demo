package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
		@NotBlank(message = "Username is required")
		@Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
		String username,

		@NotBlank(message = "Email is required")
		@Email(message = "Email must be valid")
		@Size(max = 255, message = "Email must be at most 255 characters")
		String email
) {
}
