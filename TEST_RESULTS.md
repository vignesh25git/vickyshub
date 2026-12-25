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

## Phase 2 — Leave refactor

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 24 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Copy proof (not live):

- Source copy `vickyshub_grocery_copy` on `127.0.0.1:3311` stayed at Flyway 9.
- Live MySQL on `127.0.0.1:3308` stayed at Flyway 8.
- A throwaway restore on `127.0.0.1:3312` was migrated to Flyway 10 by a backend on port 8084.
- Leave counts stayed setting 1, holiday 4, planned 24, actual 25, day_note 1.
- User 1 settings stayed year 2026, CL 6.0, EL carry 18.0, EL year 0.0, SL 18.0.
- Planned stayed CL Taken 6, EL Taken 11, SL Taken 5, EL Planned 2.
- Actual stayed SL 6, CL 6, EL 13 (1 half day).
- `leave.migration_run` for user 1 is SUCCESS.

Browser check on the throwaway UI (`127.0.0.1:5176`):

- Dashboard, Balances, Calendar, Planning, Actual Leaves, Holidays, Reports, and Settings opened with the copied records.
- `/leave/index.html` redirected to `/leave`.
- Phone layout used the collapsed menu. Desktop layout showed the same tabs.
- Grocery still opened after Leave.

## Phase 3 — Health refactor

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 26 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Copy proof (not live):

- Source copy `vickyshub_grocery_copy` on `127.0.0.1:3311` stayed at Flyway 9.
- A throwaway restore on `127.0.0.1:3313` was migrated to Flyway 11 by a backend on port 8085.
- Health counts stayed visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25.
- Inventory totals stayed qty 347.00 and min_qty 97.00.
- `health.migration_run` for user 1 is SUCCESS.

Browser check on the throwaway UI (`127.0.0.1:5177`):

- Dashboard, Doctor Visits, Medicines, Daily Schedule, Inventory, Low Stock Alerts, Vitals Tracker, and Reports opened with the copied records.
- Adding a visit saved through the per-record API, then deleting it restored the visit count to 4.
- Checking and unchecking an afternoon dose updated schedule and inventory, then restored schedule_log 1508 and qty 347.00.
- `/health/index.html` redirected to `/health`.
- Phone layout used the collapsed menu. Desktop layout showed the same tabs.
- Grocery still opened after Health.

