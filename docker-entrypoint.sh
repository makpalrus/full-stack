#!/bin/sh
set -eu

if [ -n "${DATABASE_URL:-}" ]; then
  case "$DATABASE_URL" in
    jdbc:*) export SPRING_DATASOURCE_URL="$DATABASE_URL" ;;
    postgresql://*)
      database_address=${DATABASE_URL#postgresql://}
      database_address=${database_address#*@}
      export SPRING_DATASOURCE_URL="jdbc:postgresql://${database_address}"
      ;;
    postgres://*)
      database_address=${DATABASE_URL#postgres://}
      database_address=${database_address#*@}
      export SPRING_DATASOURCE_URL="jdbc:postgresql://${database_address}"
      ;;
    *) export SPRING_DATASOURCE_URL="jdbc:$DATABASE_URL" ;;
  esac
fi

exec java -jar /app/app.jar
