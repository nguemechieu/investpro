#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
init="$root/scripts/initialize-desktop-data.sh"
db="$work/new/db.sqlite"
bash "$init" "$db"
test -f "$db"
test ! -s "$db"
test "$(stat -c %a "$db")" = 600
printf 'existing-database-fixture' > "$db"
bash "$init" "$db"
test "$(cat "$db")" = existing-database-fixture
ln -s "$db" "$work/link"
if bash "$init" "$work/link" 2>/dev/null; then exit 1; fi
test "$(cat "$db")" = existing-database-fixture
mkdir "$work/directory"
if bash "$init" "$work/directory" 2>/dev/null; then exit 1; fi
echo 'Desktop SQLite initialization: 4 scenarios passed'
