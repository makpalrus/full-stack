#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ]; then
  case "$DATABASE_URL" in
    jdbc:*) export SPRING_DATASOURCE_URL="$DATABASE_URL" ;;
    *) export SPRING_DATASOURCE_URL="jdbc:$DATABASE_URL" ;;
  esac
fi

exec java -jar /app/app.jar
