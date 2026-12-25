#!/bin/sh
set -eu

mkdir -p /backups
while true; do
  stamp=$(date +%Y-%m-%dT%H%M%S)
  tmp="/backups/vickyshub-${stamp}.sql.tmp"
  final="/backups/vickyshub-${stamp}.sql"
  if mysqldump -h mysql -uroot --single-transaction --routines --events --databases \
    vickyshub hub persona health tax grocery leave \
    > "$tmp"; then
    mv "$tmp" "$final"
  else
    rm -f "$tmp"
    echo "Backup failed for ${stamp}" >&2
  fi
  find /backups -name 'vickyshub-*.sql' -mtime +14 -delete
  find /backups -name 'vickyshub-*.sql.tmp' -mtime +1 -delete
  sleep 86400
done
