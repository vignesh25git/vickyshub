# Test results

Live database was not used. Backend tests ran with Testcontainers MySQL.

## Phase 1 — urgent fixes

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 22 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Notes:

- GroceryIntegrationTest now includes blocking user delete when leave data exists.
- The GroceryMigrationJobTest logs an expected error because that test forces a migration failure and asserts the job does not throw.
