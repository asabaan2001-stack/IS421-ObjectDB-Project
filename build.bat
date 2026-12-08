@echo off
rem Build the project on Windows: compile, copy persistence.xml, run the ObjectDB enhancer.
setlocal
cd /d "%~dp0"

set CP=lib\objectdb.jar;lib\javax.persistence-api-2.2.jar

if exist classes rmdir /s /q classes
mkdir classes

echo [1/3] javac ...
if exist sources.txt del sources.txt
for /r src\main\java %%f in (*.java) do @echo %%f>>sources.txt
javac -encoding UTF-8 -cp "%CP%" -d classes @sources.txt
if errorlevel 1 goto :error

echo [2/3] copy persistence.xml ...
xcopy /E /I /Y src\main\resources\* classes\ >nul

echo [3/3] ObjectDB enhancer ...
java -cp "%CP%" com.objectdb.Enhancer -cp classes com.katakeet.entity.Customer com.katakeet.entity.Supplier com.katakeet.entity.Batch com.katakeet.entity.Payment com.katakeet.entity.DeliveryNote
if errorlevel 1 goto :error

echo BUILD OK
goto :eof

:error
echo BUILD FAILED
exit /b 1
