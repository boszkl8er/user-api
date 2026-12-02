package com.example.demo.service.user;

import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class DeleteUserService {
	private final UserRepository repository;
	private final GetUserByIdService getUserById;

	public DeleteUserService(
		UserRepository repository,
		GetUserByIdService getUserById
	) {
		this.repository = repository;
		this.getUserById = getUserById;
	}

	public void execute(Long id) {
		getUserById.execute(id);
		repository.deleteById(id);
	}
}
