package com.example.demo.service.user;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class UpdateUserServiceTests {

	private final UserRepository repository = mock(UserRepository.class);
	private final GetUserByIdService getUserById = mock(GetUserByIdService.class);
	private final UpdateUserService service = new UpdateUserService(repository, getUserById);

	@Test
	void savesUnderPathIdIgnoringBodyId() {
		given(repository.save(any())).willAnswer(inv -> inv.getArgument(0));

		User result = service.execute(1L, new User(42L, "Leanne G", "Bret", "s@april.biz", null, null));

		assertThat(result.id()).isEqualTo(1L);
	}

	@SuppressWarnings("PMD.UnitTestContainsTooManyAsserts") // exception + "no side effect" are one behavior
	@Test
	void throws404AndSavesNothingWhenMissing() {
		given(getUserById.execute(99L)).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

		assertThatThrownBy(() -> service.execute(99L, new User(null, "A", "a", "a@b.co", null, null)))
				.isInstanceOf(ResponseStatusException.class);
		verify(repository, never()).save(any());
	}
}
