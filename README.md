# OnlyKicks

NVT project starter with a Spring Boot backend and an Angular frontend.

## Backend

Requires JDK 17 or newer, Maven, and PostgreSQL.

Copy `.env.example` to `.env` in the repository root and set `DB_PASSWORD` to the local PostgreSQL password. The `.env` file is ignored by Git. The current local database is `NVT` on port `5433`; override `DB_URL` if your PostgreSQL instance uses a different port.

The backend uses Hibernate `ddl-auto: update` during development to create and update the schema from the JPA entities.

Profile images are stored in the local RustFS S3-compatible service. Start it from the repository root before running the backend:

```powershell
docker compose up -d
```

Configure `S3_ACCESS_KEY`, `S3_SECRET_KEY`, and `JWT_SECRET` in `.env` (the JWT secret must have at least 32 characters). The backend creates the configured bucket at startup.

```powershell
cd backend
mvn spring-boot:run
```

The health endpoint is available at <http://localhost:8080/api/health>.

### Demo accounts and authentication

The frontend currently has login, registration, in-app activation, and admin user-search pages. Use the local demo accounts from the login page:

| Type | E-mail | Password |
| --- | --- | --- |
| Kupac | `kupac@onlykicks.demo` | `Kupac2026!` |
| Admin | `admin@onlykicks.demo` | `Admin2026!` |

The backend seeds these accounts in PostgreSQL on first startup. New registrations are stored as pending until the one-time activation link displayed by the app is opened. Passwords are hashed, and the admin search filters and pagination run on the server. The activation token expires after 30 minutes.

Start the backend from `backend` with `mvn spring-boot:run`, and start the Angular app from `frontend` with `npm start`. The frontend expects the backend at `http://localhost:8080`.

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
