# User API

CRUD REST API for users (fields from jsonplaceholder.typicode.com/users). Spring Boot 4.1.2, Java 21, Postgres via Spring Data JDBC, schema managed by Liquibase (YAML), Gradle (Groovy DSL).

## Commands
```bash
./gradlew bootRun     # run app on :8080; needs Docker running, auto-starts Postgres from compose.yaml
./gradlew test        # unit + Testcontainers tests; Postgres-backed tests are skipped (not failed) when Docker is off
./gradlew build       # compile + test + lint + jar
./gradlew check -x test   # lint only: Checkstyle + PMD + SpotBugs (reports in build/reports/)
docker build -t user-api . && docker run -p 8080:8080 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/users user-api
```
CI: `.github/workflows/ci.yml` (build + test + lint, docker build, push to GHCR on `main`).

## Structure
Package-by-layer under `com.example.demo`.

```
src/main/java/com/example/demo/
├── DemoApplication.java
├── controller/
│   ├── UserController.java        # REST /users
│   └── ApiExceptionHandler.java   # all errors -> ProblemDetail; 400 adds "errors": {field: message}
├── service/                       # one sub-package per feature, one service per action, method execute(...)
│   └── user/
│       ├── GetAllUsersService.java
│       ├── GetUserByIdService.java   # throws ResponseStatusException(404); reused by Update/Delete
│       ├── CreateUserService.java    # ignores client id, assigns new one
│       ├── UpdateUserService.java
│       └── DeleteUserService.java
├── repository/
│   └── UserRepository.java        # Spring Data JDBC ListCrudRepository<User, Long>
└── model/
    └── User.java                  # record + bean validation, @Table("users") + @Id
src/main/resources/
├── application.yaml               # datasource from DB_URL / DB_USER / DB_PASSWORD
└── db/changelog/
    ├── db.changelog-master.yaml   # explicit include per change file, in order
    └── changes/NNN-<what>.yaml    # one changeset per file
src/test/java/com/example/demo/        # mirrors main packages
├── PostgresTestcontainersConfiguration.java  # postgres:17 @Bean @ServiceConnection, shared by both annotations
├── PostgresRepositoryTest.java    # @DataJdbcTest + real Postgres; skipped without Docker
├── PostgresIntegrationTest.java   # @SpringBootTest + MockMvc + real Postgres; skipped without Docker
├── ApiIntegrationTest.java        # abstract base for API tests: mvc, jdbc, postJson/putJson, countRows;
│                                  #   truncates every app table (RESTART IDENTITY CASCADE) before each test
├── controller/
│   └── UserControllerTests.java   # extends ApiIntegrationTest: HTTP -> DB, asserts response + row via JdbcClient;
│                                  #   @Nested per endpoint (Post, GetAll, GetById, Put, Delete)
├── repository/
│   └── UserRepositoryTests.java   # @PostgresRepositoryTest; runs Liquibase changelog, rolls back per test
└── service/user/
    └── <Action>UserServiceTests.java  # plain JUnit + Mockito, repository mocked, no Spring
```
Test rule: new main class `x/Foo.java` -> test `x/FooTests.java` in same package. New repository -> `@PostgresRepositoryTest`; new controller -> `extends ApiIntegrationTest` with `@Nested` class per endpoint; entity-specific insert/find helpers stay in the test class. PMD allows 1 assert per test (`verify` counts); suppress `PMD.UnitTestContainsTooManyAsserts` with a reason when one behavior needs two.

Flow: `UserController` -> `<Action>UserService` -> `UserRepository` -> Postgres `users` table.

## API
| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/users` | 200 list | |
| GET | `/users/{userId}` | 200 | 404 |
| POST | `/users` | 201 | 400 |
| PUT | `/users/{userId}` | 200 | 400, 404 |
| DELETE | `/users/{userId}` | 204 | 404 |

Body: `{"name":"Leanne Graham","username":"Bret","email":"Sincere@april.biz","phone":"1-770-736-8031","website":"hildegard.org"}`
`name`, `username`, `email` required (not blank); `email` must be valid format. Errors are RFC 9457 ProblemDetail JSON.

## Rules
- Data lives in Postgres; no seed data, create users through the API.
- The `User` record is used directly as request/response body; no DTOs. Add DTOs only when the API shape needs to differ from the model.
- New features add classes to the existing layer packages (e.g. `model/Order.java`, `repository/OrderRepository.java`, `service/order/CreateOrderService.java`, `controller/OrderController.java`).
- Style: tabs, constructor injection, no Lombok. Methods/records with 2+ params: one per line, 1 tab deeper. Enforced by Checkstyle (`config/checkstyle/`), with PMD (`config/pmd/`) and SpotBugs (`config/spotbugs/`) on top; any violation fails the build.
- Lint excludes: per file/package in `config/checkstyle/suppressions.xml`, `<exclude-pattern>` in `config/pmd/ruleset.xml`, `<Match>` in `config/spotbugs/exclude.xml`; one-off in code via `@SuppressWarnings("PMD.RuleName")` / `@SuppressWarnings("checkstyle:RuleName")`.

## DB
- Local: `compose.yaml` runs `postgres:17` (db `users`, user/password `user_api`, port 5432); `spring-boot-docker-compose` starts it on `bootRun`.
- Other envs: set `DB_URL`, `DB_USER`, `DB_PASSWORD`. Defaults in `application.yaml` are local-dev only.
- Schema changes: new file `db/changelog/changes/NNN-<what>.yaml` + `include` line in master. Changeset `id` = file name, `author` = git user.
- Never edit an applied changeset (checksum fails startup); add a new one.
- New table: record with `@Table("<plural>")` + `@Id`, `<Name>Repository extends ListCrudRepository`. Avoid reserved table names (`user`, `order`).

## Boot 4 notes
- Web starter is `spring-boot-starter-webmvc`; test slice is `spring-boot-starter-webmvc-test`.
- `AutoConfigureMockMvc` / `WebMvcTest` package: `org.springframework.boot.webmvc.test.autoconfigure`.
- DB starters: `spring-boot-starter-data-jdbc`, `spring-boot-starter-liquibase`, `spring-boot-docker-compose` (developmentOnly).
- Test slices: `@DataJdbcTest` in `org.springframework.boot.data.jdbc.test.autoconfigure`, `@AutoConfigureTestDatabase` in `org.springframework.boot.jdbc.test.autoconfigure`. Liquibase runs inside `@DataJdbcTest`.
- Testcontainers 2.x: `org.testcontainers.postgresql.PostgreSQLContainer` (non-generic), artifacts `testcontainers-postgresql`, `testcontainers-junit-jupiter`.
- Mock beans: `org.springframework.test.context.bean.override.mockito.MockitoBean`.
