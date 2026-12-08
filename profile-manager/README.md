# Profile Manager: secured service-oriented Spring application

Backend: **Spring Boot 3.3 + Jersey (REST) + GraphQL + Spring Security + JWT + JPA/MySQL** (Java 21)
Frontend: **React (Vite)**

## What is in the zip

```
profile-manager/
├── docs/class-diagram.svg        <- STEP 1 (class diagram)
├── backend/                       <- Maven project (open this folder in IntelliJ)
│   └── src/main/java/ma/fstt/profiles/
│       ├── entity/        STEP 2  AppUser, Profile, Role, Permission (JPA)
│       ├── repository/    STEP 3  Spring Data JPA repositories
│       ├── service/       STEP 4  interfaces + impl/ (injection with @Autowired)
│       ├── config/ + security/    STEP 5  SecurityConfig (annotations), JWT filter, BCrypt, CORS
│       ├── jersey/        STEP 6  JAX-RS web service controller (AuthResource, ProfileResource, RoleResource)
│       └── graphql/       STEP 7  user management with GraphQL (+ resources/graphql/schema.graphqls)
└── frontend/                      <- STEP 8  React app (login form, profile, users, roles)
```

## Run it

### 1. Database
Start MySQL (XAMPP, Docker or a service). The database `profile_db` is created automatically.
Edit `backend/src/main/resources/application.properties` if your MySQL user/password is not `root` / empty.

### 2. Backend (IntelliJ, JDK 21)
1. `File > Open` and select the **backend** folder (IntelliJ detects the Maven project).
2. `File > Project Structure > Project SDK` = JDK 21.
3. Run `ProfileManagerApplication`. The API starts on http://localhost:8080.

On the first start, `DataInitializer` creates the rights, the roles and two accounts:

| username | password | role    |
|----------|----------|---------|
| admin    | admin123 | ADMIN   |
| user     | user123  | USER    |

### 3. Frontend
```
cd frontend
npm install
npm run dev        # http://localhost:5173
```
(Node.js 18+ required.)

## How it works

- **Authentication**: `POST /api/auth/login` checks the BCrypt-hashed password and returns a signed **JWT**.
  React stores it and sends `Authorization: Bearer <token>` on every request. The token lasts 1 hour (`app.jwt.expiration-ms`).
- **Roles and rights**: a role owns permissions. Spring authorities are `ROLE_ADMIN` + `USER_READ`, `USER_WRITE`, `USER_DELETE`, `PROFILE_READ`, `PROFILE_WRITE`.
  URL rules are in `SecurityConfig`; GraphQL methods use `@PreAuthorize`.
- **Sessions / CORS**: sessions are stateless (no cookie, so CSRF is disabled). CORS allows the origins listed in `app.cors.allowed-origins`
  (5173 React/Vite, 4200 Angular, 3000), including the pre-flight `OPTIONS` requests.

## REST API (Jersey, base `/api`)

| Method | Path | Who |
|--------|------|-----|
| POST | /api/auth/login | public |
| POST | /api/auth/register | public (creates a USER) |
| GET | /api/auth/me | any signed-in user |
| GET / PUT | /api/profiles/me | any signed-in user |
| GET | /api/profiles | ADMIN, MANAGER |
| GET / POST | /api/roles | ADMIN |
| GET | /api/roles/permissions | ADMIN |
| DELETE | /api/roles/{id} | ADMIN |

## GraphQL (user management, `POST /graphql`)

GraphiQL (test page): http://localhost:8080/graphiql. Click **Headers** and add
`{"Authorization": "Bearer <your token>"}` (get a token from the login endpoint).

```graphql
query { users { id username email enabled roles { name } profile { firstName lastName } } }

mutation {
  createUser(input: { username: "sara", email: "sara@fstt.ma", password: "secret1", roles: ["MANAGER"], firstName: "Sara" }) { id username }
}

mutation { assignRoles(id: 3, roles: ["USER", "MANAGER"]) { id roles { name } } }
mutation { setUserEnabled(id: 3, enabled: false) { id enabled } }
mutation { deleteUser(id: 3) }
```

## Quick test without the frontend
```
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

## Before a real deployment
Change `app.jwt.secret` (base64, 256 bits or more), the database password, and remove the demo accounts.
