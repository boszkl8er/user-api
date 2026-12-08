package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class GetAllUsersServiceTests {

	private final UserRepository repository = mock(UserRepository.class);
	private final GetAllUsersService service = new GetAllUsersService(repository);

	@Test
	void returnsAllUsersFromRepository() {
		List<User> users = List.of(new User(1L, "Leanne Graham", "Bret", "Sincere@april.biz", null, null));
		given(repository.findAllByOrderByIdAsc()).willReturn(users);

		assertThat(service.execute()).isEqualTo(users);
	}
}
