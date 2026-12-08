package com.example.demo.controller;

import com.example.demo.ApiIntegrationTest;
import com.example.demo.model.User;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTests extends ApiIntegrationTest {

	private static final User LEANNE = new User(null, "Leanne Graham", "Bret", "Sincere@april.biz", "1-770", "hildegard.org");
	private static final User ERVIN = new User(null, "Ervin Howell", "Antonette", "Shanna@melissa.tv", null, null);
	private static final String VALID_BODY = """
			{"id":42,"name":"Kurtis Weissnat","username":"Elwyn","email":"Telly@billy.biz","phone":"210-067","website":"elvis.io"}""";
	private static final User VALID_BODY_USER = new User(1L, "Kurtis Weissnat", "Elwyn", "Telly@billy.biz", "210-067", "elvis.io");
	private static final String INVALID_BODY = """
			{"name":"","email":"not-an-email"}""";

	@Nested
	class Post {

		@Test
		void returns201AndStoresRowIgnoringClientId() throws Exception {
			postJson("/users", VALID_BODY)
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.id").value(1))
					.andExpect(jsonPath("$.name").value("Kurtis Weissnat"))
					.andExpect(jsonPath("$.email").value("Telly@billy.biz"));

			assertThat(findById(1L)).contains(VALID_BODY_USER);
		}

		@Test
		void invalidReturns400WithFieldErrorsAndStoresNothing() throws Exception {
			postJson("/users", INVALID_BODY)
					.andExpect(status().isBadRequest())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
					.andExpect(jsonPath("$.errors.name").value("must not be blank"))
					.andExpect(jsonPath("$.errors.username").value("must not be blank"))
					.andExpect(jsonPath("$.errors.email").value("must be a well-formed email address"));

			assertThat(countRows("users")).isZero();
		}
	}

	@Nested
	class GetAll {

		@Test
		void returns200WithUsersOrderedById() throws Exception {
			insert(LEANNE);
			insert(ERVIN);

			mvc.perform(get("/users"))
					.andExpect(status().isOk())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$.length()").value(2))
					.andExpect(jsonPath("$[0].id").value(1))
					.andExpect(jsonPath("$[0].username").value("Bret"))
					.andExpect(jsonPath("$[1].id").value(2))
					.andExpect(jsonPath("$[1].username").value("Antonette"));
		}

	}

	@Nested
	class GetById {

		@Test
		void returns200WithAllFields() throws Exception {
			long id = insert(LEANNE);

			mvc.perform(get("/users/{id}", id))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.id").value(id))
					.andExpect(jsonPath("$.name").value("Leanne Graham"))
					.andExpect(jsonPath("$.username").value("Bret"))
					.andExpect(jsonPath("$.email").value("Sincere@april.biz"))
					.andExpect(jsonPath("$.phone").value("1-770"))
					.andExpect(jsonPath("$.website").value("hildegard.org"));
		}

		@Test
		void missingReturns404() throws Exception {
			mvc.perform(get("/users/{id}", 99))
					.andExpect(status().isNotFound())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
					.andExpect(jsonPath("$.detail").value("User 99 not found"));
		}
	}

	@Nested
	class Put {

		@Test
		void returns200AndUpdatesRow() throws Exception {
			long id = insert(LEANNE);

			putJson("/users/{id}", VALID_BODY, id)
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.id").value(id))
					.andExpect(jsonPath("$.name").value("Kurtis Weissnat"));

			assertThat(findById(id)).contains(VALID_BODY_USER);
		}

		@Test
		void invalidReturns400AndLeavesRowUnchanged() throws Exception {
			long id = insert(LEANNE);

			putJson("/users/{id}", INVALID_BODY, id)
					.andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.errors.name").exists());

			assertThat(findById(id)).contains(LEANNE.withId(id));
		}

		@Test
		void missingReturns404AndCreatesNothing() throws Exception {
			putJson("/users/{id}", VALID_BODY, 99)
					.andExpect(status().isNotFound());

			assertThat(countRows("users")).isZero();
		}
	}

	@Nested
	class Delete {

		@Test
		void returns204AndRemovesRow() throws Exception {
			long id = insert(LEANNE);

			mvc.perform(delete("/users/{id}", id))
					.andExpect(status().isNoContent());

			assertThat(countRows("users")).isZero();
		}

		@Test
		void missingReturns404() throws Exception {
			mvc.perform(delete("/users/{id}", 99))
					.andExpect(status().isNotFound());
		}
	}

	private long insert(User user) {
		return jdbc.sql("INSERT INTO users (name, username, email, phone, website) VALUES (?, ?, ?, ?, ?) RETURNING id")
				.params(user.name(), user.username(), user.email(), user.phone(), user.website())
				.query(Long.class)
				.single();
	}

	private Optional<User> findById(long id) {
		return jdbc.sql("SELECT * FROM users WHERE id = ?").param(id).query(User.class).optional();
	}
}
