package com.example.demo;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@PostgresIntegrationTest
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")
public abstract class ApiIntegrationTest {

	@Autowired
	protected MockMvc mvc;

	@Autowired
	protected JdbcClient jdbc;

	@BeforeEach
	void truncateAllTables() {
		List<String> tables = jdbc.sql("""
				SELECT tablename FROM pg_tables
				WHERE schemaname = 'public' AND tablename NOT LIKE 'databasechangelog%'""")
				.query(String.class)
				.list();
		if (!tables.isEmpty()) {
			jdbc.sql("TRUNCATE " + String.join(", ", tables) + " RESTART IDENTITY CASCADE").update();
		}
	}

	protected ResultActions postJson(
		String url,
		String body,
		Object... uriVars
	) throws Exception {
		return mvc.perform(post(url, uriVars).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	protected ResultActions putJson(
		String url,
		String body,
		Object... uriVars
	) throws Exception {
		return mvc.perform(put(url, uriVars).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	protected long countRows(String table) {
		return JdbcTestUtils.countRowsInTable(jdbc, table);
	}
}
