# User API

CRUD REST API for users (fields from jsonplaceholder.typicode.com/users). Spring Boot 4.1.2, Java 21, in-memory store (no DB), Gradle (Groovy DSL).

## Commands
```bash
./gradlew bootRun     # run app on :8080
./gradlew test        # MockMvc tests, no Docker needed
./gradlew build       # compile + test + lint + jar
./gradlew check -x test   # lint only: Checkstyle + PMD + SpotBugs (reports in build/reports/)
docker build -t user-api . && docker run -p 8080:8080 user-api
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
│   └── UserRepository.java        # ConcurrentHashMap store + AtomicLong ids, seeded with 3 users
└── model/
    └── User.java                  # record + bean validation
src/test/java/com/example/demo/        # mirrors main packages
├── controller/
│   └── UserControllerTests.java   # @WebMvcTest, services mocked; all endpoints: status, JSON, validation, 404
├── service/user/
│   └── <Action>UserServiceTests.java  # plain JUnit + Mockito, repository mocked, no Spring
└── repository/
    └── UserRepositoryTests.java   # plain JUnit, real in-memory store
```
Test rule: new main class `x/Foo.java` -> test `x/FooTests.java` in same package. PMD allows 1 assert per test (`verify` counts); suppress `PMD.UnitTestContainsTooManyAsserts` with a reason when one behavior needs two.

Flow: `UserController` -> `<Action>UserService` -> `UserRepository` -> in-memory map.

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
- Data lives in memory only; restart resets to the 3 seeded users.
- The `User` record is used directly as request/response body; no DTOs. Add DTOs only when the API shape needs to differ from the model.
- New features add classes to the existing layer packages (e.g. `model/Order.java`, `repository/OrderRepository.java`, `service/order/CreateOrderService.java`, `controller/OrderController.java`).
- Style: tabs, constructor injection, no Lombok. Methods/records with 2+ params: one per line, 1 tab deeper. Enforced by Checkstyle (`config/checkstyle/`), with PMD (`config/pmd/`) and SpotBugs (`config/spotbugs/`) on top; any violation fails the build.
- Lint excludes: per file/package in `config/checkstyle/suppressions.xml`, `<exclude-pattern>` in `config/pmd/ruleset.xml`, `<Match>` in `config/spotbugs/exclude.xml`; one-off in code via `@SuppressWarnings("PMD.RuleName")` / `@SuppressWarnings("checkstyle:RuleName")`.

## Boot 4 notes
- Web starter is `spring-boot-starter-webmvc`; test slice is `spring-boot-starter-webmvc-test`.
- `AutoConfigureMockMvc` / `WebMvcTest` package: `org.springframework.boot.webmvc.test.autoconfigure`.
- Mock beans: `org.springframework.test.context.bean.override.mockito.MockitoBean`.
