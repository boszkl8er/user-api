package com.example.demo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("users")
public record User(
	@Id Long id,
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
