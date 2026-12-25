# Health baseline from database copy

Source: copy container `vickyshub_grocery_copy` on `127.0.0.1:3311`. Live MySQL was not queried.

Flyway on the copy: 9

| Table | Count |
| --- | --- |
| visit | 4 |
| medicine | 26 |
| schedule_log | 1508 |
| inventory | 20 |
| vital | 25 |

User 1 owns all of those rows.

Inventory totals: qty 347.00, min_qty 97.00
