# Vickyshub progress

Branch now: `main`. Live stack is the merged `split-trackers` deploy.

## Decisions
- Never run `docker compose down -v`. Never delete the live volume `vickyshub_mysql_data`.
- Never commit passwords, `.env`, dumps, or real data.
- Existing Flyway scripts V1–V13 stay unchanged. Do not drop old tables or columns. `split-trackers` adds no new migrations.
- User delete is blocked when the user still has tracker data. Deactivate instead.
- Leave, Health, Personal, and Tax are done only when `*App.js` / markup files are gone, calculations live in Spring, and no source file is over 300 lines.
- Daily dumps use a timestamped name, write a `.tmp` file, and rename only after success. The dump includes `leave`.
- Live `--all-databases` dump is stored outside the repo at `/Users/vicky/vickyshub-backups/`.
- If any tracker count, total, or figure differs after deploy, restore into a new volume with the previous code, keep the original volume untouched, and stop.
- Merge to `main` only if `check.sh`, `mvn test`, `npm run build`, and `docker compose build` all pass.

## Done
- Phases 1–6 of the first full-refactor request are on `full-refactor`.
- A: README dump includes `leave`. Backups use timestamped names, a temp file, and rename only on success. Commit `4e92ee5`.
- B: Live dump `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T153909.sql` restored into throwaway MySQL. Figures matched live. App user created. `full-refactor` deployed. Flyway is 13. All recorded counts and totals matched after deploy. Every tracker `migration_run` for users 1 and 3 is SUCCESS.
- C Leave: backend split into feature controller/service/repository/entity/dto/mapper packages. Calculations stay in Spring. Frontend is real JSX. `leaveApp.js` and `LeaveMarkup.jsx` are removed. Leave source files are at most 300 lines.
- C Health: backend split into feature packages. Calculations stay in Spring (`HealthCalc`). Frontend is real JSX. `healthApp.js` and `healthMarkup.html` are removed. Health source files are at most 300 lines.
- C Personal: backend split into feature packages. Calculations stay in Spring (`PersonalCalc`, board APIs). Frontend is real JSX. `personalApp.js` and `personalMarkup.html` are removed. Personal source files are at most 300 lines.
- C Tax: backend split into feature packages. Calculations stay in Spring (`TaxCalc`, board APIs). Frontend is real JSX. `taxApp.js` and `taxMarkup.html` are removed. Tax source files are at most 300 lines.

Recorded figures before and after deploy:

- Grocery: purchase 88, item 50, price total 18562.00
- Leave: setting 1, holiday 4, planned 24, actual 25, day_note 1
- Health: visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25, qty 347.00, min_qty 97.00
- Personal: setting 1, expense_category 11, expense_subcategory 59, payment_mode 11, due 0, tax_family 6, tax_payment 11, utility_family 5, utility_bill 17, subscription_family 10, subscription 11, subscription_renewal 1, expense 71, purchase 2, document 5, rental 2, rent_payment 14, credit_card 4, cc_payment 22, cc_statement_review 12, budget 17, reminder 5, todo 8
- Personal money: expense 71228.00, purchase 14649.00, due 0.00, tax 68242.00, utility 13493.00, subscription 5517.00, rent 262658.00, budget planned 101000.00
- Tax: setting 1, fy_rule 0, year 4, month_earning 48, definition 44, deduction 80, property 8, holding 5, sale 1, dividend 3, advance_payment 16, other_income 13
- Tax money: earning gross 1858104.00, PF+VPF 78552.00, income tax 99270.00, property rent 3388958.00, interest 284599.00, principal 480881.00, holding cost 45394.45, sale 705.00, dividend 246.00, advance 5000.00, other income 62849.00
- hub.users 2

Leave checks run on `split-trackers`:
- Leave-only rule check: PASS
- `mvn test`: 36 tests, 0 failures
- `npm run build`: PASS
- Throwaway restore of the B dump: Leave counts stayed setting 1, holiday 4, planned 24, actual 25, day_note 1. Dashboard CL/EL/SL available matched overview. Planning board 24 rows / 29.5 working days. Actual board 25 rows / 24.5 days.
- Browser on throwaway copy: Dashboard, Balances, Calendar, Planning, Actual Leaves, Holidays, Reports, Settings, day modal, settings modal, and phone menu.

Health checks run on `split-trackers`:
- Health-only rule check: PASS
- `mvn test`: 37 tests, 0 failures
- `npm run build`: PASS
- Throwaway restore of the B dump: Health counts stayed visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25, qty 347.00, min_qty 97.00.
- Throwaway APIs: overview visits 4, active medicines 13, today due 10, done 0, completion 0%, running low 1, out 0. Planner 12 rows / 30 days. Alerts 1. Vitals 25. Inventory 20 / qty 347.0. Reports medicines 26, visits 4, inventory 20, low stock 1, vitals 25.
- Browser on throwaway copy: Dashboard, Doctor Visits (search Bhanu), Medicines Active 13 / Stopped 13, Daily Schedule 0 of 10, Inventory, Monthly Planner, Low Stock Alerts Foracart 3/5, Vitals, Reports cards, Add Visit cancel, phone menu, desktop layout.
- Live Health counts after Health work stayed visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25, qty 347.00, min_qty 97.00.

Personal checks run on `split-trackers`:
- Personal-only rule check: PASS
- `mvn test`: 38 tests, 0 failures
- `npm run build`: PASS
- Throwaway restore of the B dump: Personal counts and money matched the recorded figures.
- Throwaway board API: document counts matched. Expense sum 71228.0. Dashboard overdue 1, soon 3, monthSpend 899.0, monthExpenseCount 1, subMonthly 200, activeSubCount 4. Tax loggedTotal 68242.0 / 11 entries. Utilities active 5, monthEstimate 2183, next due 2026-12-25 Amma Mobile 199, soon 2. Rentals 2/2 collected. Cards 4 unpaid. Budget planned 69000 actual 899. Graphs monthTotal 899 yearTotal 69430.
- Browser on throwaway copy: Dashboard, Todo (Today / Todo / Buy list), Tax ₹68,242 / 11 entries, Utility bills 5 active / ₹2,183, Subscriptions Entertainment and Education, Expenses ₹899, Budget Plan ₹69,000 / ₹899, Expense Graph ₹899 / ₹69,430 / ₹5,786 avg, Purchases 2 / ₹14,649, Insurance & Docs 5, Rentals 2/2, Credit Cards 4 / 22 payments, Reminders 5 done, Dues empty, Settings 11 categories and 11 payment modes, Add Expense cancel, 30-day upcoming, phone menu, desktop layout.
- Live Personal counts and money after Personal work stayed at the recorded figures.

Tax checks run on `split-trackers`:
- `check.sh`: PASS
- `mvn test`: 39 tests, 0 failures
- `npm run build`: PASS
- Throwaway restore of the B dump: Tax counts and money matched the recorded figures.
- Throwaway board API: office tax 148908.0, ITR tax 207765.0, gross 1790904.0, 2 properties in calc, principal 480881.0, house property 251129.2, sale gain 276.05, advance 5000.0, other income 31420.0, dividends 246.0, take-home net 130287.0. Board compute matched `/api/tax/compute`.
- Browser on throwaway copy: Tax details ₹1,48,908 / ₹3,23,654, Computation How? gross ₹17,90,904, My definition CTC ₹20,19,456, Earnings gross ₹17,90,904, Deductions PF ₹78,552, Properties 2 of 2 / principal ₹4,80,881, Add property cancel, View property, Advance tax ₹5,000, Investments HDFC Silver ETF 377 units, Stocks & gains dividends ₹246, Other income ₹31,420, Office vs ITR ₹49,638 still needed, Take home ₹1,30,287, Slabs new regime, phone menu, desktop layout.
- Live Tax counts and money after Tax work stayed at the recorded figures.

- D: `check.sh`, `mvn test` (39 tests, 0 failures), `npm run build`, and `docker compose build` all passed. Dump `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T202209.sql`. Merged `split-trackers` into `main` (`9c86092`). Deployed without touching `vickyshub_mysql_data`. Frontend 200, `/api/health` 200, Flyway 13. All 70 recorded counts and totals matched. Every tracker `migration_run` for users 1 and 3 is SUCCESS.

## Pending
- None. A, B, C, and D are done.

## How to resume
1. Read this file, `TEST_RESULTS.md`, and `README.md`.
2. Live app is on `main` at `http://127.0.0.1:5174`.
3. Never run `docker compose down -v` or delete `vickyshub_mysql_data`.
4. Stop immediately if any count, total, or figure differs.
5. Do not claim a test passed unless it was run.
