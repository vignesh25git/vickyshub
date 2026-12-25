#!/bin/bash
set -euo pipefail

app_user="${MYSQL_USER:-vickyshub}"

mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS hub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS persona CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS health CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS tax CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS grocery CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS \`leave\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON vickyshub.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON hub.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON persona.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON health.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON tax.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON grocery.* TO '${app_user}'@'%';
GRANT ALL PRIVILEGES ON \`leave\`.* TO '${app_user}'@'%';
FLUSH PRIVILEGES;
SQL
