# final_pr

## MariaDB setup

Create the database and user before running the application.

```sql
CREATE DATABASE tournament_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'tournament_user'@'localhost' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON tournament_db.* TO 'tournament_user'@'localhost';
FLUSH PRIVILEGES;
```

The application uses MariaDB by default:

- Host: `localhost`
- Port: `3306`
- Database: `tournament_db`
- Username: `tournament_user`
- Password: `1234`

## Backend

Default execution:

```bash
./gradlew bootRun
```

Run with dummy development data:

```bash
./gradlew bootRun --args="--spring.profiles.active=dev"
```

The `dev` profile only enables development helper behavior and dummy data. The database remains MariaDB.

## Frontend

Run the backend and frontend separately.

```bash
cd frontend
npm run dev
```

The Vue app calls REST APIs through `/api`. In development, Vite proxies `/api` requests to the Spring Boot server.
To override the development proxy target, set `VITE_API_PROXY_TARGET`.

## Integrated Spring Boot mode

Build the Vue app and copy the generated files into Spring Boot static resources.

```bash
./gradlew copyFrontendBuild
./gradlew bootRun
```

This runs `frontend/npm run build` and copies `frontend/dist` into `src/main/resources/static`.
After that, Spring Boot serves both the Vue SPA and `/api/**` REST endpoints from one server.

Manual equivalent:

```bash
cd frontend
npm run build
```

Copy the contents of `frontend/dist` into `src/main/resources/static`, then run Spring Boot.
