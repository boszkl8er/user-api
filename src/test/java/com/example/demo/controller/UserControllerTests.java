package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.user.CreateUserService;
import com.example.demo.service.user.DeleteUserService;
import com.example.demo.service.user.GetAllUsersService;
import com.example.demo.service.user.GetUserByIdService;
import com.example.demo.service.user.UpdateUserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// HTTP layer: routing, status codes, JSON, validation, error format. Services mocked.
@WebMvcTest(UserController.class)
@SuppressWarnings("PMD.AvoidDuplicateLiterals") // repeated URLs read clearer than constants in tests
class UserControllerTests {

	private static final User LEANNE = new User(1L, "Leanne Graham", "Bret", "Sincere@april.biz", "1-770", "hildegard.org");
	private static final String VALID_BODY = """
			{"name":"Leanne Graham","username":"Bret","email":"Sincere@april.biz"}""";
	private static final String INVALID_BODY = """
			{"name":"","email":"not-an-email"}""";
	private static final ResponseStatusException NOT_FOUND =
			new ResponseStatusException(HttpStatus.NOT_FOUND, "User 99 not found");

	@Autowired
	MockMvc mvc;

	@MockitoBean
	GetAllUsersService getAllUsersService;
	@MockitoBean
	GetUserByIdService getUserByIdService;
	@MockitoBean
	CreateUserService createUserService;
	@MockitoBean
	UpdateUserService updateUserService;
	@MockitoBean
	DeleteUserService deleteUserService;

	// GET /users

	@Test
	void getAllReturns200WithList() throws Exception {
		given(getAllUsersService.execute()).willReturn(List.of(LEANNE));

		mvc.perform(get("/users"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$[0].username").value("Bret"));
	}

	// GET /users/{userId}

	@Test
	void getByIdReturns200() throws Exception {
		given(getUserByIdService.execute(1L)).willReturn(LEANNE);

		mvc.perform(get("/users/{id}", 1))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("Sincere@april.biz"));
	}

	@Test
	void getByIdMissingReturns404() throws Exception {
		given(getUserByIdService.execute(99L)).willThrow(NOT_FOUND);

		mvc.perform(get("/users/{id}", 99))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value("User 99 not found"));
	}

	// POST /users

	@Test
	void createReturns201() throws Exception {
		given(createUserService.execute(any())).willReturn(LEANNE);

		mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void createInvalidReturns400WithFieldErrors() throws Exception {
		mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(INVALID_BODY))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.errors.name").value("must not be blank"))
				.andExpect(jsonPath("$.errors.username").value("must not be blank"))
				.andExpect(jsonPath("$.errors.email").value("must be a well-formed email address"));

		verifyNoInteractions(createUserService);
	}

	// PUT /users/{userId}

	@Test
	void updateReturns200() throws Exception {
		given(updateUserService.execute(eq(1L), any())).willReturn(LEANNE);

		mvc.perform(put("/users/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void updateInvalidReturns400() throws Exception {
		mvc.perform(put("/users/{id}", 1).contentType(MediaType.APPLICATION_JSON).content(INVALID_BODY))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists());

		verifyNoInteractions(updateUserService);
	}

	@Test
	void updateMissingReturns404() throws Exception {
		given(updateUserService.execute(eq(99L), any())).willThrow(NOT_FOUND);

		mvc.perform(put("/users/{id}", 99).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
				.andExpect(status().isNotFound());
	}

	// DELETE /users/{userId}

	@Test
	void deleteReturns204() throws Exception {
		mvc.perform(delete("/users/{id}", 1))
				.andExpect(status().isNoContent());
	}

	@Test
	void deleteMissingReturns404() throws Exception {
		willThrow(NOT_FOUND).given(deleteUserService).execute(99L);

		mvc.perform(delete("/users/{id}", 99))
				.andExpect(status().isNotFound());
	}
}
