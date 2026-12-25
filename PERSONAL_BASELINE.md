# Personal baseline from database copy

Source: copy container `vickyshub_grocery_copy` on `127.0.0.1:3311`. Live MySQL was not queried.

Flyway on the copy: 9

| Table | Count |
| --- | --- |
| setting | 1 |
| expense_category | 11 |
| expense_subcategory | 59 |
| payment_mode | 11 |
| due | 0 |
| tax_family | 6 |
| tax_payment | 11 |
| utility_family | 5 |
| utility_bill | 17 |
| subscription_family | 10 |
| subscription | 11 |
| subscription_renewal | 1 |
| expense | 71 |
| purchase | 2 |
| document | 5 |
| rental | 2 |
| rent_payment | 14 |
| credit_card | 4 |
| cc_payment | 22 |
| cc_statement_review | 12 |
| budget | 17 |
| reminder | 5 |
| todo | 8 |

User 1 owns the expense rows.

Money totals:

| Total | Amount |
| --- | --- |
| expense amount | 71228.00 |
| purchase amount | 14649.00 |
| due amount | 0.00 |
| tax payment amount | 68242.00 |
| utility bill amount | 13493.00 |
| subscription amount | 5517.00 |
| rent payment amount | 262658.00 |
| budget planned | 101000.00 |
