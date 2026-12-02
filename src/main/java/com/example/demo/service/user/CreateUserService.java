package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class CreateUserService {
	private final UserRepository repository;

	public CreateUserService(UserRepository repository) {
		this.repository = repository;
	}

	public User execute(User user) {
		return repository.save(user.withId(null));
	}
}
