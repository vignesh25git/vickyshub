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

## Phase 4 — Personal refactor

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 28 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Copy proof (not live):

- Source copy `vickyshub_grocery_copy` on `127.0.0.1:3311` stayed at Flyway 9.
- Live MySQL on `127.0.0.1:3308` stayed at Flyway 8.
- A throwaway restore on `127.0.0.1:3314` was migrated to Flyway 12 by a backend on port 8086.
- Personal counts stayed setting 1, expense_category 11, expense_subcategory 59, payment_mode 11, due 0, tax_family 6, tax_payment 11, utility_family 5, utility_bill 17, subscription_family 10, subscription 11, subscription_renewal 1, expense 71, purchase 2, document 5, rental 2, rent_payment 14, credit_card 4, cc_payment 22, cc_statement_review 12, budget 17, reminder 5, todo 8.
- Money totals stayed expense 71228.00, purchase 14649.00, due 0.00, tax 68242.00, utility 13493.00, subscription 5517.00, rent 262658.00, budget planned 101000.00.
- `persona.migration_run` for user 1 is SUCCESS.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Dashboard, Todo, Tax, Utility bills, Subscriptions, Expenses, Budget Plan, Expense Graph, Purchases, Insurance & Docs, Rentals, Credit Cards, Reminders, Dues, and Settings opened with the copied records.
- Tax logged payments stayed ₹68,242 across 11 entries.
- Adding a todo saved through the per-record API, then deleting it restored the todo count to 8.
- `/personal/index.html` redirected to `/personal`.
- Phone layout used the collapsed menu. Desktop layout showed the same tabs.
- Grocery still opened after Personal.

## Phase 5 — Tax refactor

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 31 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Copy proof (not live):

- Source copy `vickyshub_grocery_copy` on `127.0.0.1:3311` stayed at Flyway 9.
- Live MySQL on `127.0.0.1:3308` stayed at Flyway 8.
- A throwaway restore on `127.0.0.1:3314` was migrated to Flyway 13 by a backend on port 8086.
- Tax counts stayed setting 1, fy_rule 0, year 4, month_earning 48, definition 44, deduction 80, property 8, holding 5, sale 1, dividend 3, advance_payment 16, other_income 13.
- Money totals stayed earning gross 1858104.00, PF+VPF 78552.00, income tax 99270.00, property rent 3388958.00, interest 284599.00, principal 480881.00, holding cost 45394.45, sale 705.00, dividend 246.00, advance 5000.00, other income 62849.00.
- Compute results for FY 2024-25, 2025-26, 2026-27, and 2027-28 matched the recorded old API results, including used tax, total income, house property, and 80C raw.
- Dashboard for FY 2026-27 stayed cheaper new, newTax 148908.0, oldTax 323654.0, TDS remain 49638.0.
- FY 2026-27 Property 2 stayed `hasLoan` true, interest 284599.00, principal 480881.00.
- `tax.migration_run` for user 1 is SUCCESS.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Tax details, Computation, My definition, Earnings, Deductions, Properties, Advance tax, Investments, Stocks & gains, Other income, Office vs ITR, Take home, and Slabs opened with the copied records.
- Computation How? opened the Office gross salary breakdown.
- Adding a holding saved through the per-record API, then deleting it restored the holding count to 5.
- `/tax/index.html` redirected to `/tax`.
- Phone layout used the collapsed menu. Desktop layout showed the same tabs.
- Grocery still opened after Tax.

## Phase 6 — security and operations

Commands:

```
cd backend && mvn test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
```

Results:

- `mvn test`: 35 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Exit 0.
- `npm run build`: Vite built the frontend. Exit 0.
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.

Failures: none.

Notes:

- SecurityIntegrationTest covers CSRF on login, lock after 5 failed sign-ins, ending an inactive user's session, export requiring sign-in, and admin deactivate.
- The GroceryMigrationJobTest logs an expected error because that test forces a migration failure and asserts the job does not throw.
- Testcontainers MySQL sometimes logs a connection retry while the container is still starting. Those tests still finished with 0 failures.

Copy proof (not live):

- Source copy `vickyshub_grocery_copy` on `127.0.0.1:3311` stayed at Flyway 9.
- Live MySQL on `127.0.0.1:3308` stayed at Flyway 8.
- A throwaway restore on `127.0.0.1:3314` stayed at Flyway 13. Grocery purchases stayed 88 after the CSRF save check.
- Login without a CSRF token returned 403. Login with CSRF returned 200.
- Grocery, Leave, Health, Personal, and Tax export APIs returned 200 for the signed-in throwaway user.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Sign-in succeeded with CSRF.
- Backup & Restore downloaded Personal, Mother's Health, Tax, Grocery, and Leave exports.
- Grocery opened with 88 purchases. Adding a purchase saved through CSRF, then deleting it restored 88 purchases, 50 items, and ₹18,562.00.
- Phone layout used the collapsed menu.

## split-trackers — Health

Commands:

```
Health-only rule check
cd backend && ./mvnw test
cd frontend && npm run build
```

Results:

- Health-only rule check: PASS. `healthApp.js` and `healthMarkup.html` are gone. No `dangerouslySetInnerHTML`. Health source files are at most 300 lines.
- `./mvnw test`: 37 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Includes `HealthBoardMatchTest`.
- `npm run build`: Vite built the frontend. Exit 0.

Copy proof (not live):

- Throwaway restore of `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T153909.sql` on `127.0.0.1:3317`. Health counts stayed visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25, qty 347.00, min_qty 97.00.
- Overview: visits 4, active medicines 13, today due 10, done 0, completion 0%, running low 1, out of stock 0.
- Planner 12 rows for 30 days. Alerts 1 (Foracart 3/5). Vitals 25. Reports medicines 26, visits 4, inventory 20, low stock 1, vitals 25.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Dashboard matched the overview figures. Recent visit 14 Oct 2026, Dr. Subha, Surya Hospital, Review. Low stock Foracart 3/5.
- Doctor Visits listed 4 cards. Search `Bhanu` left 1 card. Add Visit opened and Cancel closed it.
- Medicines showed Active 13 and Stopped 13. Daily Schedule showed 0 of 10 taken today.
- Inventory listed 20 rows. Monthly Planner listed the 30-day buy plan. Low Stock Alerts showed Foracart. Vitals showed 25 readings with pagination. Reports showed the six report cards.
- Phone menu opened. Desktop layout showed the visits search box.
- Live Health counts stayed visit 4, medicine 26, schedule_log 1508, inventory 20, vital 25, qty 347.00, min_qty 97.00.

## split-trackers — Personal

Commands:

```
Personal-only rule check
cd backend && ./mvnw test
cd frontend && npm run build
```

Results:

- Personal-only rule check: PASS. `personalApp.js` and `personalMarkup.html` are gone. No `dangerouslySetInnerHTML`. Personal source files are at most 300 lines.
- `./mvnw test`: 38 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Includes `PersonalBoardMatchTest`.
- `npm run build`: Vite built the frontend. Exit 0.

Copy proof (not live):

- Throwaway restore of `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T153909.sql` on `127.0.0.1:3318`. Personal counts stayed setting 1, expense_category 11, expense_subcategory 59, payment_mode 11, due 0, tax_family 6, tax_payment 11, utility_family 5, utility_bill 17, subscription_family 10, subscription 11, subscription_renewal 1, expense 71, purchase 2, document 5, rental 2, rent_payment 14, credit_card 4, cc_payment 22, cc_statement_review 12, budget 17, reminder 5, todo 8.
- Personal money stayed expense 71228.00, purchase 14649.00, due 0.00, tax 68242.00, utility 13493.00, subscription 5517.00, rent 262658.00, budget planned 101000.00.
- Board API: dashboard overdue 1, soon 3, monthSpend 899.0, 1 expense, subMonthly 200, 4 active. Tax logged 68242.0 / 11. Utilities active 5, month estimate 2183, next due 2026-12-25 Amma Mobile 199. Rentals 2/2. Cards 4. Budget planned 69000 actual 899. Graphs month 899 year 69430.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Dashboard overdue 1, 3 due in 7 days, month spent ₹899, subs ₹200 / 4 active. Attention listed Advance Tax, Amma Mobile, Hathway Internet. 30-day upcoming added ICICI, Icloud, BSNL Landline.
- Todo Today showed the overdue tax and Amma Mobile. Todo All showed Hair Cut. Buy list All showed 7 items.
- Tax showed ₹68,242 / 11 entries. Utility bills showed 5 active / ₹2,183. Subscriptions showed Entertainment and Education.
- Expenses December 2026 showed ₹899 / 1 entry. Budget Plan showed planned ₹69,000 and actual ₹899. Expense Graph showed ₹899, ₹69,430, and ₹5,786 avg.
- Purchases listed Chair ₹14,250 and Mosquito Bat ₹399. Insurance & Docs listed 5 documents. Rentals showed 2 flats, 2/2 collected. Credit Cards showed 4 cards and 22 payments.
- Reminders All listed 5 done items. Dues was empty. Settings listed 11 categories and 11 payment modes. Add Expense opened and Cancel closed it.
- Phone menu opened. Desktop layout showed the sidebar.
- Live Personal counts and money stayed at the recorded figures.

## split-trackers — Tax

Commands:

```
./check.sh
cd backend && ./mvnw test
cd frontend && npm run build
```

Results:

- `check.sh`: PASS. Leave, Health, Personal, and Tax have no `*App.js` or markup files, no `dangerouslySetInnerHTML`, and no source file over 300 lines.
- `./mvnw test`: 39 tests, 0 failures, 0 errors. `BUILD SUCCESS`. Includes `TaxBoardMatchTest`.
- `npm run build`: Vite built the frontend. Exit 0.

Copy proof (not live):

- Throwaway restore of `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T153909.sql` on `127.0.0.1:3319`. Tax counts stayed setting 1, fy_rule 0, year 4, month_earning 48, definition 44, deduction 80, property 8, holding 5, sale 1, dividend 3, advance_payment 16, other_income 13.
- Tax money stayed earning gross 1858104.00, PF+VPF 78552.00, income tax 99270.00, property rent 3388958.00, interest 284599.00, principal 480881.00, holding cost 45394.45, sale 705.00, dividend 246.00, advance 5000.00, other income 62849.00.
- Board API: office tax 148908.0, ITR tax 207765.0, gross 1790904.0, 2 properties, principal 480881.0, house property 251129.2, sale gain 276.05, advance 5000.0, other 31420.0, dividends 246.0, take-home net 130287.0. Board compute matched `/api/tax/compute`.

Browser check on the throwaway UI (`127.0.0.1:5178`):

- Tax details showed new regime ₹1,48,908 cheaper and old regime ₹3,23,654. Planned TDS for December ₹12,410.
- Computation opened How? for office gross salary ₹17,90,904.
- My definition showed gross for tax ₹17,90,904, PF+VPF ₹78,552, CTC ₹20,19,456.
- Earnings showed gross ₹17,90,904 and December planned TDS ₹12,410.
- Deductions showed PF from salary ₹78,552.
- Properties showed 2 of 2 in calculation, principal ₹4,80,881, house property ₹2,51,129. Add property opened and Cancel closed it. View showed net ₹1,88,663.
- Advance tax total ₹5,000. Investments listed HDFC Silver ETF 377 units. Stocks & gains showed dividends ₹246. Other income total ₹31,420.
- Office vs ITR showed ₹49,638 still needed on salary. Take home November net ₹1,30,287. Slabs showed the new-regime bands.
- Phone menu opened. Desktop layout showed the sidebar.
- Live Tax counts and money stayed at the recorded figures.

## D — merge and deploy

Commands:

```
./check.sh
cd backend && ./mvnw test
cd frontend && npm run build
docker compose -f docker/docker-compose.yml --env-file docker/.env build
docker compose -f docker/docker-compose.yml --env-file docker/.env up -d --build
```

Results:

- `check.sh`: PASS
- `./mvnw test`: 39 tests, 0 failures, 0 errors. `BUILD SUCCESS`
- `npm run build`: PASS
- `docker compose build`: `vickyshub-backend` and `vickyshub-frontend` built. Exit 0.
- Backup: `/Users/vicky/vickyshub-backups/vickyshub-all-2026-12-25T202209.sql`
- Merged `split-trackers` into `main` as `9c86092` and deployed. Volume `vickyshub_mysql_data` was kept.
- After deploy: frontend 200, `/api/health` 200, Flyway 13.
- All 70 recorded counts and totals matched.
- `migration_run` for grocery, leave, health, persona, and tax, users 1 and 3: SUCCESS.
- Live login page loaded at `http://127.0.0.1:5174/login`. Signed-in tracker screens on live were not opened because the live password was not used.

