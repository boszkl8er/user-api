package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetAllUsersService {
	private final UserRepository repository;

	public GetAllUsersService(UserRepository repository) {
		this.repository = repository;
	}

	public List<User> execute() {
		return repository.findAllByOrderByIdAsc();
	}
}
