@echo off
REM ========================================
REM Nevta Payment Form - Setup Script
REM ========================================

echo.
echo ========================================
echo Nevta Payment Form Setup
echo ========================================
echo.

REM Check if Maven is installed
echo Checking Maven installation...
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven and try again
    exit /b 1
)
echo Maven found!

echo.
echo ========================================
echo Building Project...
echo ========================================
call mvn clean package

if %errorlevel% neq 0 (
    echo ERROR: Build failed!
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo NEXT STEPS:
echo 1. Ensure MySQL is running
echo 2. Create database: nevta_db
echo 3. Update MySQL credentials in application.properties if needed
echo 4. Run the application: mvn spring-boot:run
echo 5. Open browser: http://localhost:8080
echo.
pause

