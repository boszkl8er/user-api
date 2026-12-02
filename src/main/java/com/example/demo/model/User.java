package com.example.demo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record User(
	Long id,
	@NotBlank String name,
	@NotBlank String username,
	@NotBlank @Email String email,
	String phone,
	String website
) {
	public User withId(Long newId) {
		return new User(newId, name, username, email, phone, website);
	}
}
