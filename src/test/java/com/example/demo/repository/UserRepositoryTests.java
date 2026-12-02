package com.example.demo.repository;

import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryTests {

	private final UserRepository repository = new UserRepository();

	@Test
	void seededWithThreeSampleUsers() {
		assertThat(repository.findAll()).extracting(User::username)
				.containsExactly("Bret", "Antonette", "Samantha");
	}

	@Test
	void saveWithoutIdAssignsNextId() {
		User saved = repository.save(new User(null, "Kurtis", "Elwyn", "k@billy.biz", null, null));

		assertThat(saved.id()).isEqualTo(4L);
	}

	@Test
	void saveWithExistingIdReplacesUser() {
		repository.save(new User(1L, "Leanne G", "Bret", "s@april.biz", null, null));

		assertThat(repository.findById(1L)).hasValueSatisfying(u -> assertThat(u.name()).isEqualTo("Leanne G"));
	}

	@Test
	void deleteRemovesUser() {
		repository.deleteById(2L);

		assertThat(repository.findById(2L)).isEmpty();
	}

	@Test
	void findByIdMissingReturnsEmpty() {
		assertThat(repository.findById(99L)).isEmpty();
	}
}
