#!/usr/bin/env bash
# Bootstrap a clean local SQLite file; never copy a developer database into an image.
set -eu
if [ "$#" -ne 1 ]; then
  echo "Usage: initialize-desktop-data.sh DATABASE_PATH" >&2
  exit 2
fi
db=$1
umask 077
mkdir -p "$(dirname -- "$db")"
if [ -L "$db" ]; then
  echo "Local database must not be a symbolic link." >&2
  exit 1
fi
if [ -e "$db" ]; then
  if [ ! -f "$db" ]; then
    echo "Local database path is not a regular file." >&2
    exit 1
  fi
  exit 0
fi
# SQLite initializes its schema on first use. Noclobber protects existing data.
if ! (set -C; : > "$db"); then
  echo "Unable to initialize the local database without overwriting data." >&2
  exit 1
fi
