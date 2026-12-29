# Cat Management: backend

REST API for a cat food catalogue, cat profiles and a feeding log. The React frontend is in `../cat-management-front`. The previous Java app is in `../cat-management-old`.

Stack: Spring Boot 4.2, Kotlin 2.4, Java 25, Maven, PostgreSQL 18, Flyway, Spring Data JPA, Spring Security.

## Commands

Docker must be running for everything except the unit tests.

| Task | Command |
|---|---|
| Run locally | `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` |
| Unit and architecture tests | `./mvnw test` |
| All tests, including integration (`*IT`) | `./mvnw verify` |
| One integration test | `./mvnw verify -Dit.test=CatIT` |

The `local` profile starts PostgreSQL from `compose.yaml`, loads sample foods, enables Swagger UI at `/swagger-ui.html` and creates the admin `admin` / `admin-local`.

## Architecture

Hexagonal, as in "Get Your Hands Dirty on Clean Architecture". It was chosen because there are real business rules: login lockout, cat ownership and feeding validation.

Three contexts, each with the same packages:

```
user | food | cat
  adapter/in/web             controllers, request and response types
  adapter/out/persistence    JPA entities, repositories, mapping
  application/port/in        use cases and their self-validating input models
  application/port/out       what the use cases need from outside
  application/domain/model   plain Kotlin with the business rules
  application/domain/service use case implementations
common                       validation, errors, paging, security configuration
```

`ArchitectureTest` enforces these rules:

- Dependencies point inward. The domain model uses no Spring or JPA.
- `common` and `user` depend on no other context, and nor does `food`.
- `cat` reaches `food` only through `cat/adapter/out/food`, using `food`'s incoming ports.

## Conventions

- `in` is a Kotlin keyword, so package names need backticks: `` port.`in` ``.
- Input rules (format, length, range) go in the command class, which calls `validateSelf(this)` last in `init`. Business rules go in the domain model and throw `BusinessRuleException`.
- Annotate free text that reaches the database with `@field:StorableText`; PostgreSQL rejects NUL characters.
- Limits exist in three places that must match: the command class, the Flyway migration and the frontend's Zod schema.
- Web adapters take the user ID from `AppPrincipal` and pass it into the use case. Cat lookups are always scoped to the owner, so another user's cat answers 404, not 403.
- Errors are `ProblemDetail`, with an `errors` array of `field` and `message` where a field is to blame: 400 for bad input, 422 for a broken business rule, 409 for a conflict.
- Timestamps are `Instant`, birth dates `LocalDate`. When a calendar day matters, the client sends its time zone.
- Do not write comments. Names carry the meaning; design reasons belong in this file.
- Never edit a migration that has been released; add a new one.

## Design reasons

- The PostgreSQL version appears in `compose.yaml` and in `PostgresContainer`; change both together.
- Changing a cat, or logging a feeding, locks the cat row first, so the birth date and the feedings are checked against each other.
- A birth date is checked only when it changes. It may have been accepted in a time zone where it was already the next day.
- A feeding copies the food's name, so the log survives renaming or deleting the food.
- `Clock` ticks in microseconds because PostgreSQL stores no more, so a saved time reads back unchanged.
- Food search lowercases both sides in SQL. Kotlin's rules differ for letters such as `İ`.
- Every list sorts by ID last, so items never repeat or go missing between pages.
- `accept-float-as-int: false` and `JsonConfig` stop Jackson from saving 4.9 as 4, or `false` as "false".

## Security

- Password and Google sign-in both end in a server-side session cookie. There are no tokens in the browser. Sessions are in memory, so a restart signs everyone out.
- Writes need the CSRF token: read the `XSRF-TOKEN` cookie and send it as `X-XSRF-TOKEN`. `GET /api/auth/csrf` issues the cookie.
- A client may send `X-Expected-User` with a user ID. If someone else is signed in by then, the answer is 412. The frontend always does this, because browser windows share one session. `/api/auth/**` ignores the header on purpose: signing out must always end the session, even from an outdated window.
- A user has either a password or a Google identity, never both. Accounts are deliberately not linked by email, because usernames are not verified.
- `LoginUseCase` returns null on failure instead of throwing, so that the failed attempt is committed.
- Hash passwords outside transactions. bcrypt is slow and would otherwise hold a database connection.
- Login always verifies a hash, so response time does not reveal which usernames exist or are locked. The hash for unknown users is computed at startup for the same reason.
- bcrypt reads only 72 bytes, so longer passwords are refused at registration and never match at login.
- `secure: true` is set for the session cookie because Tomcat sees only plain HTTP behind a TLS proxy.
- Permissions in `/api/auth/me` come from the session, so a changed role applies from the next sign-in.
- Google sign-in reads only the ID token. Access tokens are never used, so they are not stored, and Google's UserInfo endpoint is not called.
- Roles: `VIEWER` reads food, `ADMIN` also writes it. Everyone manages their own cats.
