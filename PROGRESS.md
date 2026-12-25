# Vickyshub full refactor progress

Branch: `full-refactor` (from `grocery-refactor`)

## Decisions
- Never touch the live MySQL container, volume, or port 3308 data. Tests use Testcontainers. Copy databases only if a copy is created from a dump without writing to live.
- Existing Flyway scripts V1–V9 stay unchanged. New scripts only. Old tables and columns are kept.
- User delete is blocked when the user still has tracker data. Admin should deactivate the user instead.
- Grocery correction-pair delete and 500-character migration messages were already done on `grocery-refactor` and stay in place.
- Tax missing `hasLoan` keeps the current runtime behaviour.
- Leave JSON import runs only when that user's leave tables are empty and `json_import_done` is false. A SUCCESS migration run is never repeated, so deleted rows are not re-imported.
- Leave screens stay the same. The React page lives under `src/features/leave` and `/leave/index.html` redirects to `/leave`.

## Done
- Created `full-refactor` from `grocery-refactor`.
- Phase 1: Tax, Personal, and Health show a load error and refuse to save after a failed load. User delete is blocked when any tracker data exists, with a deactivate message. Startup data copy and grocery migration failures no longer stop the app. Grocery correction-pair deletes were already fixed on `grocery-refactor`.
- Phase 2: Leave backend is in `com.vickyshub.leave` with feature packages. Flyway V10 adds user foreign keys, composite planned/actual keys, and leave migration tables. Startup leave copy was removed from `DataMigrationService`. One-time per-user leave migration compares counts and actual-day totals, logs skips, and does not re-import deleted data. React Leave page is at `/leave`. Copy counts matched the recorded baseline after migration on a throwaway restore.

## Pending
- Phase 3: Health refactor.
- Phase 4: Personal refactor.
- Phase 5: Tax refactor.
- Phase 6: security, operations, README.

## How to resume
1. Check out `full-refactor`.
2. Read this file and `TEST_RESULTS.md`.
3. Continue the first pending phase.
4. After each phase: `mvn test`, `npm run build`, `docker compose build`, update `TEST_RESULTS.md`, commit, and push.
5. For Leave copy proof, dump `vickyshub_grocery_copy` on port 3311 into a throwaway MySQL. Do not migrate the live database or the grocery copy.
