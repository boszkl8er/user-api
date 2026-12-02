package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UpdateUserService {
	private final UserRepository repository;
	private final GetUserByIdService getUserById;

	public UpdateUserService(
		UserRepository repository,
		GetUserByIdService getUserById
	) {
		this.repository = repository;
		this.getUserById = getUserById;
	}

	public User execute(
		Long id,
		User input
	) {
		getUserById.execute(id);
		return repository.save(input.withId(id));
	}
}
