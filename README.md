# Blogging API

A Spring Boot REST API for registering users, signing in, creating and browsing blogs, and editing or deleting one's own blogs. Each blog expires after six months; the existing scheduled cleanup removes expired blogs.

## Tech stack

Java 21, Spring Boot, Spring MVC, Spring Security, Spring Data JPA, MySQL, JJWT, Lombok and Maven. Integration tests use H2 in MySQL compatibility mode.

## Run locally

1. Install Java 21 and Maven 3.9+.
2. Create a MySQL database called `blogging_db`.
3. Configure database credentials and a private, random Base64-encoded JWT signing key of at least 32 bytes. For example, generate a key using `openssl rand -base64 32`. Keep it outside Git.
4. Set the environment variables (PowerShell examples below):

   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "<your database password>"
   $env:JWT_SECRET = "<generated Base64 key>"
   mvn spring-boot:run
   ```

   In bash, use `export DB_USERNAME=...`, `export DB_PASSWORD=...` and `export JWT_SECRET=...` instead.

   Optional: `DB_URL` defaults to `jdbc:mysql://localhost:3306/blogging_db`. `JWT_EXPIRATION_MS` defaults to 3,600,000 (one hour). The application listens on port 8082.

Run tests with `mvn test`; the test profile uses an isolated in-memory H2 database and a test-only key, so a local MySQL database and JWT environment variable are not needed.

The repository retains its original `main/java`, `main/resources` and `test/java` layout; Maven is configured accordingly.

## REST endpoints

| Method | Endpoint | Authentication |
| --- | --- | --- |
| POST | `/api/users` | Public registration |
| POST | `/api/auth/login` | Public login |
| GET | `/api/blogs?page=0&size=10` | Public, paginated |
| GET | `/api/blogs/search?author=Alice&page=0&size=10` | Public, paginated case-insensitive author search |
| GET | `/api/blogs/{id}` | Public |
| POST | `/api/blogs` | Bearer access token |
| PUT | `/api/blogs/{id}` | Bearer access token, blog owner only |
| DELETE | `/api/blogs/{id}` | Bearer access token, blog owner only |

Registration request: `{"name":"Alice","email":"alice@example.com","password":"YourStrongPassword123!"}`

Login request: `{"email":"alice@example.com","password":"YourStrongPassword123!"}`

Login returns an `accessToken`. Send it in the header of each protected request:

```http
Authorization: Bearer <accessToken>
```

Create and update request body:

```json
{"title":"Learning Spring Boot","content":"My first post","category":"Java"}
```

Author identity comes from the authenticated JWT, not the request body. For older clients, an optional `authorId` is accepted only if it matches the authenticated user. Invalid or expired tokens return 401; a valid user attempting to change another author's blog receives 403. The API is stateless and passwords are hashed using PBKDF2. This implements access tokens only; refresh tokens, revocation and account management are not included.

## Pagination

Both list and search use Spring Data `Pageable` and repository-level queries. Page numbering is zero-based, default size is 10, and allowed size is 1–100. Expired blogs are excluded. Results are ordered by creation time descending and then ID descending.

Response shape:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

Each item in a non-empty `content` array uses the existing blog response DTO (ID, title, content, category, author details and timestamps). Author search previously returned a plain list; it now returns this same paginated object.
