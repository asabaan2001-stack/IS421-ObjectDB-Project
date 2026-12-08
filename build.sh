#!/usr/bin/env bash
# Build the project: compile all sources, copy persistence.xml, enhance entity classes for ObjectDB.
set -e
cd "$(dirname "$0")"

CP="lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"

rm -rf classes
mkdir -p classes

echo "[1/3] javac ..."
javac -encoding UTF-8 -cp "$CP" -d classes $(find src/main/java -name '*.java')

echo "[2/3] copy persistence.xml ..."
cp -r src/main/resources/. classes/

echo "[3/3] ObjectDB enhancer ..."
java -cp "$CP" com.objectdb.Enhancer -cp classes \
    com.katakeet.entity.Customer \
    com.katakeet.entity.Supplier \
    com.katakeet.entity.Batch \
    com.katakeet.entity.Payment \
    com.katakeet.entity.DeliveryNote

echo "BUILD OK"
