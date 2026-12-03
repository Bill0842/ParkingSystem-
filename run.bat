@echo off
rem Compile and run Parking Management System (requires JDK 17+)
cd /d %~dp0
if not exist out mkdir out
javac -encoding UTF-8 -d out src\parking\*.java
if errorlevel 1 (
    echo Compile failed.
    pause
    exit /b 1
)
java -cp out parking.ParkingApp
pause
