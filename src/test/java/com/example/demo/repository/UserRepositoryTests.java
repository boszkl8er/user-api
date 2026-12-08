package com.example.demo.repository;

import com.example.demo.PostgresRepositoryTest;
import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@PostgresRepositoryTest
class UserRepositoryTests {

	private static final String BRET = "Bret";

	@Autowired
	private UserRepository repository;

	@Test
	void saveWithoutIdAssignsGeneratedId() {
		User saved = repository.save(user(BRET));

		assertThat(saved.id()).isNotNull();
	}

	@Test
	void findAllByOrderByIdAscReturnsUsersSortedById() {
		repository.save(user(BRET));
		repository.save(user("Antonette"));

		assertThat(repository.findAllByOrderByIdAsc()).extracting(User::username)
				.containsExactly(BRET, "Antonette");
	}

	@Test
	void saveWithExistingIdUpdatesRow() {
		User saved = repository.save(user(BRET));

		repository.save(new User(saved.id(), "Leanne G", BRET, "s@april.biz", null, null));

		assertThat(repository.findById(saved.id())).hasValueSatisfying(u -> assertThat(u.name()).isEqualTo("Leanne G"));
	}

	@Test
	void deleteByIdRemovesRow() {
		User saved = repository.save(user(BRET));

		repository.deleteById(saved.id());

		assertThat(repository.findById(saved.id())).isEmpty();
	}

	@Test
	void findByIdMissingReturnsEmpty() {
		assertThat(repository.findById(Long.MAX_VALUE)).isEmpty();
	}

	@Test
	void rejectsNullName() {
		User noName = new User(null, null, BRET, "s@april.biz", null, null);

		assertThatThrownBy(() -> repository.save(noName))
				.isInstanceOf(DataAccessException.class)
				.hasStackTraceContaining("null value in column \"name\"");
	}

	private static User user(String username) {
		return new User(null, "Leanne Graham", username, username + "@april.biz", null, null);
	}
}
