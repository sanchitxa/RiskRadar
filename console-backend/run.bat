@echo off
rem Compile and run RiskRadar (Windows). Needs a JDK and the MySQL Connector/J jar in lib\
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\riskradar\*.java || exit /b 1
java -cp "out;lib\*" riskradar.Main
