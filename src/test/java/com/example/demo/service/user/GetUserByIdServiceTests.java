package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class GetUserByIdServiceTests {

	private final UserRepository repository = mock(UserRepository.class);
	private final GetUserByIdService service = new GetUserByIdService(repository);

	@Test
	void returnsUserWhenFound() {
		User leanne = new User(1L, "Leanne Graham", "Bret", "Sincere@april.biz", null, null);
		given(repository.findById(1L)).willReturn(Optional.of(leanne));

		assertThat(service.execute(1L)).isEqualTo(leanne);
	}

	@Test
	void throws404WhenMissing() {
		given(repository.findById(99L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.execute(99L))
				.isInstanceOfSatisfying(ResponseStatusException.class,
						e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
	}
}
