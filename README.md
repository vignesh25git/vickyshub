# Vickyshub

Vickyshub is a personal hub for Leave, Mother's Health, Tax, Grocery, and Personal trackers. Each signed-in person keeps their own records.

## Run

1. Copy `docker/.env.example` to `docker/.env` and set passwords. Do not commit `docker/.env`.
2. Build and start the stack:

```
docker compose -f docker/docker-compose.yml --env-file docker/.env up -d --build
```

3. Open `http://127.0.0.1:5174`.

The live MySQL port is `127.0.0.1:3308`. The backend uses the non-root MySQL user in `DB_USER`. Existing databases created before this user need the one-time steps below before the backend can start with that user.

Dev stack:

```
docker compose -f docker/docker-compose.dev.yml --env-file docker/.env up -d --build
```

Dev UI: `http://127.0.0.1:5175`.

Local backend and frontend without Docker:

```
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```

## HTTPS cookies

Set `SESSION_COOKIE_SECURE=true` in `docker/.env` when the site is served over HTTPS. Leave it `false` for local HTTP.

## Back up

The `backup` service writes a dump to a temporary file, then renames it to `docker/backups/vickyshub-YYYY-MM-DDTHHMMSS.sql` only after the dump succeeds. It keeps 14 days.

Manual dump:

```
stamp=$(date +%Y-%m-%dT%H%M%S)
tmp="docker/backups/vickyshub-${stamp}.sql.tmp"
final="docker/backups/vickyshub-${stamp}.sql"
mkdir -p docker/backups
docker exec vickyshub_mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines --events --databases vickyshub hub persona health tax grocery `leave`' > "$tmp" && mv "$tmp" "$final"
```

The dump includes the `leave` database.

Each signed-in person can also export one tracker from **Backup & Restore**.

Do not commit dumps. This repository is public.

## Restore

1. Stop the backend and frontend.
2. Restore into MySQL:

```
docker exec -i vickyshub_mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < docker/backups/vickyshub-YYYY-MM-DDTHHMMSS.sql
```

3. Start the backend and frontend again.

Restore replaces the current database contents with the dump. Take a fresh dump first if you may need the current data.

## Roll back

Application rollback:

```
git checkout <previous-commit>
docker compose -f docker/docker-compose.yml --env-file docker/.env up -d --build
```

If a Flyway script already ran, restore the matching database dump from before that upgrade. Do not edit old Flyway scripts.

## Existing database: create the app user

These steps are for a database that was first created with only the root user. Run them yourself. They are not applied automatically.

1. Take a dump.
2. Set `DB_USER` and `DB_USER_PASSWORD` in `docker/.env`.
3. Create the app user and grants with the root account:

```
docker exec -i vickyshub_mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' <<SQL
CREATE USER IF NOT EXISTS 'vickyshub'@'%' IDENTIFIED BY 'your-app-password';
GRANT ALL PRIVILEGES ON vickyshub.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON hub.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON persona.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON health.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON tax.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON grocery.* TO 'vickyshub'@'%';
GRANT ALL PRIVILEGES ON \`leave\`.* TO 'vickyshub'@'%';
FLUSH PRIVILEGES;
SQL
```

Use the same user name and password as `DB_USER` and `DB_USER_PASSWORD`.

4. Restart the backend.

## Upgrade to MySQL 8.4

Do not change the MySQL image until you choose to upgrade. The stack stays on MySQL 8.0 until then.

1. Take a dump and keep it outside the live volume.
2. Stop the stack.
3. Change the MySQL image in `docker/docker-compose.yml` from `mysql:8.0` to `mysql:8.4`.
4. Start MySQL and read the container logs until it is ready.
5. Start the backend and frontend.
6. Check login and one screen from each tracker.

If 8.4 does not start cleanly, stop the stack, put `mysql:8.0` back, restore the dump into a fresh volume, and start again.
