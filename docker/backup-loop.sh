#!/bin/sh
set -eu

mkdir -p /backups
while true; do
  stamp=$(date +%F)
  mysqldump -h mysql -uroot --single-transaction --routines --events --databases \
    vickyshub hub persona health tax grocery leave \
    > "/backups/vickyshub-${stamp}.sql"
  find /backups -name 'vickyshub-*.sql' -mtime +14 -delete
  sleep 86400
done
