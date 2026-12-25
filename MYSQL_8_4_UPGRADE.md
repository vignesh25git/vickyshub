# Upgrade to MySQL 8.4

Do not upgrade automatically. The running stack stays on MySQL 8.0 until you follow these steps.

1. Write a full dump of `vickyshub`, `hub`, `persona`, `health`, `tax`, `grocery`, and `leave`.
2. Copy that dump off the live volume.
3. Stop the Vickyshub stack.
4. Change the MySQL image from `mysql:8.0` to `mysql:8.4` in the compose file you use.
5. Start MySQL and wait until the logs show it is ready.
6. Start the backend and frontend.
7. Sign in and open Leave, Health, Tax, Grocery, and Personal.

Rollback: stop the stack, restore `mysql:8.0`, restore the dump into a new volume, and start the stack again.
