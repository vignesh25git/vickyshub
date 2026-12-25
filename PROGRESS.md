# Vickyshub progress

Branch: `full-refactor` (from `grocery-refactor`)

## Decisions
- Never run `docker compose down -v`. Never delete the live volume `vickyshub_mysql_data`.
- Never commit passwords, `.env`, dumps, or real data.
- Existing Flyway scripts V1–V13 stay unchanged. Do not drop old tables or columns.
- User delete is blocked when the user still has tracker data. Deactivate instead.
- Leave, Health, Personal, and Tax package refactors kept the old screens by wrapping large `*App.js` and markup files. That is not the final split. Those files still need Grocery-style feature classes and real JSX.
- Daily dumps use a timestamped name, write a `.tmp` file, and rename only after success. The dump includes `leave`.
- Live deploy happens only after an `--all-databases` dump is stored outside the repo and restored into a throwaway MySQL.
- If any tracker count, total, or figure differs after deploy, restore into a new volume with the previous code, keep the original volume untouched, and stop.
- `split-trackers` must keep the same screens, results, and database. No new Flyway scripts.
- Merge to `main` only if `check.sh`, `mvn test`, `npm run build`, and `docker compose build` all pass.

## Done
- Phases 1–6 of the first full-refactor request are on `full-refactor` at `8352a51`.
- Grocery already follows the small-file Grocery pattern.
- Throwaway verify containers and servers from that work were stopped. Live stack remains `vickyshub_mysql`, `vickyshub_backend`, `vickyshub_frontend`.

## Pending
- A: README dump includes `leave`. Backups use timestamped names, a temp file, and rename only on success.
- B: Dump live `--all-databases` outside the repo, restore into throwaway MySQL, record all tracker figures, add env values, create the app user, deploy `full-refactor`, compare figures, and show each `migration_run` status.
- C: Branch `split-trackers`. Split Leave, Health, Personal, and Tax into Grocery-style backend packages and real JSX. Remove `*App.js` and `*Markup` files. No `dangerouslySetInnerHTML`. All calculations in Spring. No source file over 300 lines. Same screens, results, and database. No new migrations. Tests that prove results match. `check.sh` that fails on any broken rule. Commit and push after each tracker.
- D: Only if `check.sh`, `mvn test`, `npm run build`, and `docker compose build` all pass: back up, merge into `main`, deploy, compare figures. Otherwise keep B running and list unmet items.

## How to resume
1. Read this file, `TEST_RESULTS.md`, and `README.md`.
2. Continue the first pending item: A, then B, then C, then D.
3. Never run `docker compose down -v` or delete `vickyshub_mysql_data`.
4. Stop immediately if any count, total, or figure differs.
5. Do not claim a test passed unless it was run.
