# final_pr

## Development mode

Run the backend and frontend separately.

```bash
./gradlew bootRun
```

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
