@echo off
REM Compile and run the Course Registration System (Windows)
cd /d "%~dp0.."
if not exist out mkdir out
dir /s /b src\crs\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (del sources.txt & pause & exit /b 1)
del sources.txt
java -cp out crs.main.Main
