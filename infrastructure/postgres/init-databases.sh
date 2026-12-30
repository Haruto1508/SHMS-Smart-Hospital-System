#!/bin/bash
set -euo pipefail

# Creates one isolated PostgreSQL database and dedicated user per microservice.
DB_PASSWORD="${SHMS_DB_PASSWORD:-change_me_shms_db}"

SERVICES=(
  keycloak
  patient
  organization
  hr
  scheduling
  appointment
  reception
  clinical
  diagnostic
  workflow
  billing
  pharmacy
  notification
  cms
  reporting
)

for svc in "${SERVICES[@]}"; do
  db_name="${svc}_db"
  user_name="${svc}_user"

  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    DO \$\$
    BEGIN
      IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '${user_name}') THEN
        CREATE ROLE ${user_name} LOGIN PASSWORD '${DB_PASSWORD}';
      END IF;
    END
    \$\$;
    SELECT 'CREATE DATABASE ${db_name} OWNER ${user_name}'
      WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '${db_name}')\gexec
    GRANT ALL PRIVILEGES ON DATABASE ${db_name} TO ${user_name};
EOSQL
  echo "Initialized database '${db_name}' owned by '${user_name}'."
done

# Creates a single modular monolith database (shms_db) with one isolated schema per domain module.
MODULAR_DB="shms_db"
MODULAR_USER="shms_user"
DOMAIN_SCHEMAS=(
  patient
  organization
  hr
  scheduling
  appointment
  reception
  clinical
  diagnostic
  workflow
  billing
  pharmacy
  notification
  cms
  reporting
)

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
  DO \$\$
  BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '${MODULAR_USER}') THEN
      CREATE ROLE ${MODULAR_USER} LOGIN PASSWORD '${DB_PASSWORD}';
    END IF;
  END
  \$\$;
  SELECT 'CREATE DATABASE ${MODULAR_DB} OWNER ${MODULAR_USER}'
    WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = '${MODULAR_DB}')\gexec
  GRANT ALL PRIVILEGES ON DATABASE ${MODULAR_DB} TO ${MODULAR_USER};
EOSQL

for schema_name in "${DOMAIN_SCHEMAS[@]}"; do
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$MODULAR_DB" <<-EOSQL
    CREATE SCHEMA IF NOT EXISTS ${schema_name} AUTHORIZATION ${MODULAR_USER};
EOSQL
done
echo "Initialized modular database '${MODULAR_DB}' with ${#DOMAIN_SCHEMAS[@]} isolated schemas."
