@echo off
rem Run the Swing GUI.
setlocal
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -cp "classes;lib\objectdb.jar;lib\javax.persistence-api-2.2.jar" com.chickdist.Main gui
