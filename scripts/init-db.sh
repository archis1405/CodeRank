#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE authdb;
    CREATE DATABASE submissiondb;
    CREATE DATABASE resultdb;
    GRANT ALL PRIVILEGES ON DATABASE authdb TO codex;
    GRANT ALL PRIVILEGES ON DATABASE submissiondb TO codex;
    GRANT ALL PRIVILEGES ON DATABASE resultdb TO codex;
EOSQL

echo "Databases created: authdb, submissiondb, resultdb"
