# Leave baseline from database copy

Source: copy container `vickyshub_grocery_copy` on `127.0.0.1:3311`. Live MySQL was not queried.

Flyway on the copy: 9

| Table | Count |
| --- | --- |
| setting | 1 |
| holiday | 4 |
| planned_leave | 24 |
| actual_leave | 25 |
| day_note | 1 |

User 1 settings: year 2026, CL available 6.0, EL carry 18.0, EL year 0.0, SL available 18.0

Planned: CL Taken 6, EL Taken 11, SL Taken 5, EL Planned 2

Actual: SL 6, CL 6, EL 13 (1 half day)
