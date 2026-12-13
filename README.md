# OnlyKicks

NVT project starter with a Spring Boot backend and an Angular frontend.

## Backend

Requires JDK 17 or newer, Maven, and PostgreSQL.

Copy `.env.example` to `.env` in the repository root and set `DB_PASSWORD` to the local PostgreSQL password. The `.env` file is ignored by Git. The current local database is `NVT` on port `5433`; override `DB_URL` if your PostgreSQL instance uses a different port.

The backend uses Hibernate `ddl-auto: update` during development to create and update the schema from the JPA entities.

```powershell
cd backend
mvn spring-boot:run
```

The health endpoint is available at <http://localhost:8080/api/health>.

### Frontend authentication preview

The frontend currently has login, registration, in-app activation, and admin user-search pages. Use the local demo accounts from the login page:

| Type | E-mail | Password |
| --- | --- | --- |
| Kupac | `kupac@onlykicks.demo` | `Kupac2026!` |
| Admin | `admin@onlykicks.demo` | `Admin2026!` |

New demo registrations stay pending until the one-time activation link is opened in the app. The current authentication and user search are frontend-only previews; they are not persisted in PostgreSQL and do not provide server-side security yet. The backend API, password hashing, profile-image object storage, and server-side user filters are the next integration work.

## Frontend

Requires Node.js and npm.

```powershell
cd frontend
npm ci
npm start
```

Create a production build with:

```powershell
npm run build
```
