# Vickyshub full refactor progress

Branch: `full-refactor` (from `grocery-refactor`)

## Decisions
- Never touch the live MySQL container, volume, or port 3308 data. Tests use Testcontainers. Copy databases only if a copy is created from a dump without writing to live.
- Existing Flyway scripts V1–V12 stay unchanged. New scripts only. Old tables and columns are kept.
- User delete is blocked when the user still has tracker data. Admin should deactivate the user instead.
- Grocery correction-pair delete and 500-character migration messages were already done on `grocery-refactor` and stay in place.
- Tax missing `hasLoan` keeps the current runtime behaviour.
- Leave JSON import runs only when that user's leave tables are empty and `json_import_done` is false. A SUCCESS migration run is never repeated, so deleted rows are not re-imported.
- Leave screens stay the same. The React page lives under `src/features/leave` and `/leave/index.html` redirects to `/leave`.
- Health JSON import runs only when that user's health tables are empty and `json_import_done` is false. A SUCCESS migration run is never repeated.
- Health screens stay the same. The React page lives under `src/features/health` and `/health/index.html` redirects to `/health`.
- Health inventory backups may omit `active`. A missing `active` flag is treated as unset and recomputed from the matching medicine.
- Personal JSON import runs only when that user's personal tables are empty and `json_import_done` is false. A SUCCESS migration run is never repeated.
- Personal screens stay the same. The React page lives under `src/features/personal` and `/personal/index.html` redirects to `/personal`.
- Personal JPA entity names that collide with other trackers use `PersonalSetting` and `PersonalPurchase`.
- Tax JSON import runs only when that user's tax tables are empty and `json_import_done` is false. A SUCCESS migration run is never repeated.
- Tax screens stay the same. The React page lives under `src/features/tax` and `/tax/index.html` redirects to `/tax`.
- A missing Tax `hasLoan` still counts loan interest and principal when interest or principal is greater than zero. Saving a missing `hasLoan` still stores false, matching the previous backend.

## Done
- Created `full-refactor` from `grocery-refactor`.
- Phase 1: Tax, Personal, and Health show a load error and refuse to save after a failed load. User delete is blocked when any tracker data exists, with a deactivate message. Startup data copy and grocery migration failures no longer stop the app. Grocery correction-pair deletes were already fixed on `grocery-refactor`.
- Phase 2: Leave backend is in `com.vickyshub.leave` with feature packages. Flyway V10 adds user foreign keys, composite planned/actual keys, and leave migration tables. Startup leave copy was removed from `DataMigrationService`. One-time per-user leave migration compares counts and actual-day totals, logs skips, and does not re-import deleted data. React Leave page is at `/leave`. Copy counts matched the recorded baseline after migration on a throwaway restore.
- Phase 3: Health backend is in `com.vickyshub.health` with feature packages. Flyway V11 adds user foreign keys, a composite schedule/medicine key, and health migration tables. Startup health copy was removed from `DataMigrationService`. One-time per-user health migration compares visit, medicine, schedule, inventory, and vital counts plus inventory quantity, logs skips, and does not re-import deleted data. React Health page is at `/health`. Copy counts matched the recorded baseline after migration on a throwaway restore.
- Phase 4: Personal backend is in `com.vickyshub.personal` with feature packages. Flyway V12 adds user foreign keys, composite child keys, and personal migration tables. Startup personal copy was removed from `DataMigrationService`. One-time per-user personal migration compares counts and money totals, logs skips, and does not re-import deleted data. React Personal page is at `/personal`. Copy counts and totals matched the recorded baseline after migration on a throwaway restore.
- Phase 5: Tax backend is in `com.vickyshub.tax` with feature packages. Flyway V13 adds user foreign keys, composite child keys, and tax migration tables. Startup tax copy was removed from `DataMigrationService`. One-time per-user tax migration compares counts and money totals, logs skips, and does not re-import deleted data. React Tax page is at `/tax`. Copy counts, totals, compute results, and dashboard figures matched the recorded baseline after migration on a throwaway restore.

## Pending
- Phase 6: security, operations, README.

## How to resume
1. Check out `full-refactor`.
2. Read this file and `TEST_RESULTS.md`.
3. Continue the first pending phase.
4. After each phase: `mvn test`, `npm run build`, `docker compose build`, update `TEST_RESULTS.md`, commit, and push.
5. Do not migrate the live database or the grocery copy. Use Testcontainers or a throwaway restore.
