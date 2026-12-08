package com.example.demo.repository;

import com.example.demo.model.User;
import java.util.List;
import org.springframework.data.repository.ListCrudRepository;

public interface UserRepository extends ListCrudRepository<User, Long> {
	List<User> findAllByOrderByIdAsc();
}
