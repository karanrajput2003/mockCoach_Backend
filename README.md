# MockCoach Backend

Spring Boot 4 / Java 21 REST API for MockCoach, an AI-powered mock interview platform.
Stateless JWT authentication (access token in the response body, refresh token in an HttpOnly cookie).

## Run locally

1. Start PostgreSQL and create/choose a database.
2. Set the environment variables listed in `.env.example` (in IntelliJ: *Run > Edit Configurations > Environment variables*).
   `DB_PASSWORD` and `JWT_SECRET` are **required** - the app refuses to start without them.
3. `./mvnw spring-boot:run` (API on `http://localhost:8181`)

## Auth API

All responses use the envelope `{ "timeStamp": "...", "data": {...}, "error": {...} }` (one of `data` / `error` is set).

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/signup` | public | Body `{name, email, password}`. Returns the created user (201). |
| POST | `/api/v1/auth/signin` | public | Body `{email, password}`. Returns `{id, accessToken}` and sets the `refreshToken` HttpOnly cookie. |
| POST | `/api/v1/auth/refresh` | refresh cookie | Returns a new `accessToken` and rotates the cookie. |
| POST | `/api/v1/auth/logout` | public | Clears the refresh cookie (204). |
| GET | `/api/v1/auth/me` | `Authorization: Bearer <accessToken>` | Returns the current user. |

Frontend note: call the API with `credentials: "include"` so the browser sends/stores the refresh cookie, and add your
frontend origin to `CORS_ALLOWED_ORIGINS`.

## Tests

`./mvnw test` - `JwtServiceTest` needs nothing; `MockCoachApplicationTests` needs a running PostgreSQL plus the env vars above.
