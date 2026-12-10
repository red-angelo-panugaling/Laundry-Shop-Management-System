@echo off
title Laundry Shop Management System
echo ==========================================
echo   Laundry Shop Management System
echo ==========================================
echo.

:: Navigate to the project directory (works even from Desktop shortcut)
cd /d "C:\Users\Admin\Downloads\Laundry Shop Management System\Laundry Shop Management System"

:: Check if Java is available
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH!
    echo Please install Java and try again.
    pause
    exit /b
)

:: Check if build exists
if not exist "build\classes\auth\LoginForm.class" (
    echo ERROR: Project has not been built yet!
    echo Please open the project in NetBeans and do Run ^> Clean and Build.
    pause
    exit /b
)

:: Run the application
echo Starting application...
java -cp "build\classes;lib\*" auth.LoginForm

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Application failed to start.
    echo.
    echo Possible issues:
    echo   1. MySQL server is not running
    echo   2. Database 'laundry_shop' has not been created
    echo   3. Check config.properties for correct DB settings
    echo.
    pause
)
