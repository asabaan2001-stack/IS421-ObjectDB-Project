@echo off
rem Run the console demo (seeds the database on first run, then prints CRUD + all JPQL results).
setlocal
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp "classes;lib\objectdb.jar;lib\javax.persistence-api-2.2.jar" com.chickdist.Main %*
