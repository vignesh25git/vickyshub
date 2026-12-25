# Tax baseline from database copy

Source: copy container `vickyshub_grocery_copy` on `127.0.0.1:3311`. Live MySQL was not queried.

Old Tax API results were recorded from a throwaway restore on `127.0.0.1:3314` with the backend on port 8086, before the Tax refactor.

Flyway on the copy: 9

| Table | Count |
| --- | --- |
| setting | 1 |
| fy_rule | 0 |
| year | 4 |
| month_earning | 48 |
| definition | 44 |
| deduction | 80 |
| property | 8 |
| holding | 5 |
| sale | 1 |
| dividend | 3 |
| advance_payment | 16 |
| other_income | 13 |

Years: 2024-25, 2025-26, 2026-27, 2027-28. Current FY 2026-27, regime new.

Money totals:

| Total | Amount |
| --- | --- |
| month earning gross components | 1858104.00 |
| month PF + VPF | 78552.00 |
| month income tax deducted | 99270.00 |
| property rent | 3388958.00 |
| property interest | 284599.00 |
| property principal | 480881.00 |
| holding qty × price + charges | 45394.45 |
| sale amount | 705.00 |
| dividend | 246.00 |
| advance tax | 5000.00 |
| other income | 62849.00 |

Old compute results:

| FY | used tax | used ti | used total | new tax | old tax | hp | c80raw |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 2024-25 | 15392.900000000001 | 607858.0 | 0.0 | 15392.900000000001 | 35111.600000000006 | 607857.6 | 0.0 |
| 2025-26 | 10392.900000000001 | 607858.0 | 0.0 | 10392.900000000001 | 34071.600000000006 | 607857.6 | 0.0 |
| 2026-27 | 199739.8 | 1998699.0 | 207765.0 | 199739.8 | 371609.69999999995 | 251129.19999999998 | 559433.0 |
| 2027-28 | 11964.35 | 639287.0 | 0.0 | 11964.35 | 38357.4 | 607857.6 | 0.0 |

Old dashboard for FY 2026-27: cheaper new, newTax 148908.0, oldTax 323654.0, TDS remain 49638.0.

FY 2026-27 Property 2 has `hasLoan` true, interest 284599.00, principal 480881.00. A missing `hasLoan` keeps the current TaxCalc rule: loan interest and principal count when interest or principal is greater than zero.
