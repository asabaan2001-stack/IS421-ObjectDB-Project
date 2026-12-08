#!/usr/bin/env bash
# Run the Swing GUI.
set -e
cd "$(dirname "$0")"
CP="classes:lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"
java -Dfile.encoding=UTF-8 -cp "$CP" com.chickdist.Main gui
