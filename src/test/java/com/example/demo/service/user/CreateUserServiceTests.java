package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CreateUserServiceTests {

	private final UserRepository repository = mock(UserRepository.class);
	private final CreateUserService service = new CreateUserService(repository);

	@Test
	void dropsClientIdBeforeSaving() {
		given(repository.save(any())).willAnswer(inv -> inv.getArgument(0, User.class).withId(10L));

		service.execute(new User(1L, "Kurtis", "Elwyn", "k@billy.biz", null, null));

		verify(repository).save(argThat(u -> u.id() == null));
	}

	@Test
	void returnsSavedUser() {
		given(repository.save(any())).willAnswer(inv -> inv.getArgument(0, User.class).withId(10L));

		assertThat(service.execute(new User(null, "Kurtis", "Elwyn", "k@billy.biz", null, null)).id()).isEqualTo(10L);
	}
}
