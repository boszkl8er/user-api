# User API

Spring Boot 4 / Java 21 REST API managing users in Postgres (Spring Data JDBC, Liquibase migrations).

```bash
./gradlew bootRun                     # http://localhost:8080 (Docker must be running; starts Postgres from compose.yaml)
./gradlew build                       # tests + lint + jar; DB tests use Testcontainers (skipped if Docker is off)

docker compose up -d                  # Postgres only, if running the image yourself
docker build -t user-api .
docker run -p 8080:8080 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/users user-api
```

| Env var | Default (local dev) |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/users` |
| `DB_USER` | `user_api` |
| `DB_PASSWORD` | `user_api` |

Schema lives in `src/main/resources/db/changelog/` and is applied on startup. The table starts empty; create users with POST.

```bash
curl localhost:8080/users
curl localhost:8080/users/1
curl -X POST localhost:8080/users -H 'Content-Type: application/json' \
  -d '{"name":"Kurtis Weissnat","username":"Elwyn.Skiles","email":"Telly.Hoeger@billy.biz"}'
curl -X PUT localhost:8080/users/1 -H 'Content-Type: application/json' \
  -d '{"name":"Leanne G","username":"Bret","email":"Sincere@april.biz"}'
curl -X DELETE localhost:8080/users/1
```

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/users` | 200 | |
| GET | `/users/{userId}` | 200 | 404 |
| POST | `/users` | 201 | 400 |
| PUT | `/users/{userId}` | 200 | 400, 404 |
| DELETE | `/users/{userId}` | 204 | 404 |

Validation error example (400, `application/problem+json`):
```json
{"status":400,"title":"Bad Request","detail":"Validation failed","instance":"/users",
 "errors":{"email":"must be a well-formed email address","name":"must not be blank","username":"must not be blank"}}
```

See `.github/workflows/ci.yml` for CI/CD.
