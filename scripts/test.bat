@echo off
cd /d "%~dp0.."
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (del sources.txt & pause & exit /b 1)
del sources.txt
java -cp out crs.test.TestRunner
pause
