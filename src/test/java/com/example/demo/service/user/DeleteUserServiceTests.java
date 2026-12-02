package com.example.demo.service.user;

import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class DeleteUserServiceTests {

	private final UserRepository repository = mock(UserRepository.class);
	private final GetUserByIdService getUserById = mock(GetUserByIdService.class);
	private final DeleteUserService service = new DeleteUserService(repository, getUserById);

	@Test
	void deletesExistingUser() {
		service.execute(1L);

		verify(repository).deleteById(1L);
	}

	@SuppressWarnings("PMD.UnitTestContainsTooManyAsserts") // exception + "no side effect" are one behavior
	@Test
	void throws404AndDeletesNothingWhenMissing() {
		given(getUserById.execute(99L)).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

		assertThatThrownBy(() -> service.execute(99L)).isInstanceOf(ResponseStatusException.class);
		verify(repository, never()).deleteById(any());
	}
}
