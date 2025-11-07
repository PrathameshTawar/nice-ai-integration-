@echo off
REM Run script for AI Summary Generator
REM This script attempts to run the application

echo Starting AI Summary Generator...

REM Check if Maven is available
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo Maven found. Running with Maven...
    mvn clean compile exec:java
    goto :end
)

echo Maven not found. Please install Maven or use the following manual steps:
echo 1. Download dependencies (OkHttp, Gson, org.json)
echo 2. Compile: javac -cp "dependencies/*" src/main/java/com/nice/pathways/*.java
echo 3. Run: java -cp "dependencies/*;src/main/java" com.nice.pathways.MainApp
echo.
echo For now, the project will use fallback summaries (no API token required).

:end
pause

