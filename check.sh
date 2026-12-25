#!/bin/sh
set -eu
root=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
fail=0

fail_rule() {
  echo "FAIL: $1"
  fail=1
}

for tracker in leave health personal tax; do
  front="$root/frontend/src/features/$tracker"
  back="$root/backend/src/main/java/com/vickyshub/$tracker"
  if [ ! -d "$front" ]; then
    fail_rule "missing frontend tracker $tracker"
    continue
  fi
  if [ ! -d "$back" ]; then
    fail_rule "missing backend tracker $tracker"
    continue
  fi
  find "$front" "$back" -type f \( -name '*App.js' -o -name '*Markup*' -o -name '*markup*' \) | while read -r file; do
    echo "FAIL: leftover markup/app file $file"
    exit 1
  done || fail=1
  if grep -R --include='*.js' --include='*.jsx' -n 'dangerouslySetInnerHTML' "$front" >/dev/null 2>&1; then
    fail_rule "$tracker uses dangerouslySetInnerHTML"
  fi
  if grep -R --include='*.js' --include='*.jsx' -n -E 'getBalances|analyzeDateRange|validatePlannedLeave|validateActualLeave|forecastBalances|isDueOnDate\s*\(|doseAmount\s*\(|bpStatus\s*\(|dosesBeforeStart\s*\(' "$front" >/dev/null 2>&1; then
    fail_rule "$tracker frontend still calculates leave/health/personal/tax results"
  fi
  find "$front" "$back" -type f \( -name '*.js' -o -name '*.jsx' -o -name '*.java' -o -name '*.css' \) | while read -r file; do
    lines=$(wc -l < "$file" | tr -d ' ')
    if [ "$lines" -gt 300 ]; then
      echo "FAIL: $file has $lines lines"
      exit 1
    fi
  done || fail=1
done

if [ "$fail" -ne 0 ]; then
  echo "check.sh failed"
  exit 1
fi
echo "check.sh passed"
