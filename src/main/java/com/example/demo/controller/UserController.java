package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.user.CreateUserService;
import com.example.demo.service.user.DeleteUserService;
import com.example.demo.service.user.GetAllUsersService;
import com.example.demo.service.user.GetUserByIdService;
import com.example.demo.service.user.UpdateUserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {
	private final GetAllUsersService getAllUsersService;
	private final GetUserByIdService getUserByIdService;
	private final CreateUserService createUserService;
	private final UpdateUserService updateUserService;
	private final DeleteUserService deleteUserService;

	public UserController(
		GetAllUsersService getAllUsersService,
		GetUserByIdService getUserByIdService,
		CreateUserService createUserService,
		UpdateUserService updateUserService,
		DeleteUserService deleteUserService
	) {
		this.getAllUsersService = getAllUsersService;
		this.getUserByIdService = getUserByIdService;
		this.createUserService = createUserService;
		this.updateUserService = updateUserService;
		this.deleteUserService = deleteUserService;
	}

	@GetMapping
	public List<User> findAll() {
		return getAllUsersService.execute();
	}

	@GetMapping("/{userId}")
	public User findById(@PathVariable Long userId) {
		return getUserByIdService.execute(userId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public User create(@Valid @RequestBody User user) {
		return createUserService.execute(user);
	}

	@PutMapping("/{userId}")
	public User update(
		@PathVariable Long userId,
		@Valid @RequestBody User user
	) {
		return updateUserService.execute(userId, user);
	}

	@DeleteMapping("/{userId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long userId) {
		deleteUserService.execute(userId);
	}
}
