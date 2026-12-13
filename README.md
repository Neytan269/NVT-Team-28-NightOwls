# OnlyKicks

NVT project starter with a Spring Boot backend and an Angular frontend.

## Backend

Requires JDK 17 or newer and Maven.

```powershell
cd backend
mvn spring-boot:run
```

The health endpoint is available at <http://localhost:8080/api/health>.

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
