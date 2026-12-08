#!/usr/bin/env bash
# Run the console demo (seeds the database on first run, then prints CRUD + all JPQL results).
set -e
cd "$(dirname "$0")"
CP="classes:lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"
java -Dfile.encoding=UTF-8 -cp "$CP" com.chickdist.Main "$@"
