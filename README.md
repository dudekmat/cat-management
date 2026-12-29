# Cat Management: backend

API for a cat food catalogue, cat profiles and a feeding log, built with Spring Boot and Kotlin.

## Run it

You need Java 25 and Docker.

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

This starts PostgreSQL, loads sample foods and creates an admin: `admin` / `admin-local`. The API runs on http://localhost:8080, with documentation at http://localhost:8080/swagger-ui.html. Then start the frontend in `../cat-management-front`.

Run all tests with `./mvnw verify`.

## Google sign-in

Optional. Without it, the app offers only username and password.

1. In [Google Cloud Console](https://console.cloud.google.com/), choose or create a project and configure the OAuth consent screen.
2. Create an OAuth client ID of type **Web application**.
3. Add the authorized redirect URI `http://localhost:5173/login/oauth2/code/google`. For production, add the same path on your own domain.
4. Start the backend with both variables set:

```sh
GOOGLE_CLIENT_ID=... GOOGLE_CLIENT_SECRET=... ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Google accounts start as viewers and are separate from password accounts. To make one an admin, set `role = 'ADMIN'` for it in the `app_user` table; it applies from the next sign-in.

## Production settings

| Variable | Purpose |
|---|---|
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | PostgreSQL connection, with a URL such as `jdbc:postgresql://host:5432/cat_management` |
| `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD` | First admin, created on startup if missing. Existing accounts are never changed. |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google sign-in; set both or neither |
| `SERVER_FORWARD_HEADERS_STRATEGY=framework` | Needed behind a reverse proxy, so redirects and secure cookies use the public HTTPS address |

Do not use the `local` profile in production. The app expects:

- HTTPS, ended at a reverse proxy that overwrites any `X-Forwarded-*` headers sent by clients.
- One origin for everything: the proxy sends `/api`, `/oauth2` and `/login/oauth2` to the backend, and serves the built frontend for all other paths, falling back to `index.html`.
- One backend instance, because sessions are kept in memory.
