@echo off
REM ============================================================
REM  Hospital Management System - Windows Compile & Run Script
REM  (PostgreSQL version + FlatLaf)
REM  Usage: Double-click this file OR run from project root:
REM         .\compile_and_run.bat
REM ============================================================

setlocal enabledelayedexpansion

REM ---- Auto-detect JARs in lib\ ------------------------------
set CLASSPATH=out
for %%f in (lib\*.jar) do (
    set CLASSPATH=!CLASSPATH!;%%f
    echo [INFO] Including JAR: %%f
)

REM ---- Compile -----------------------------------------------
if not exist out mkdir out

echo [INFO] Compiling...
javac -encoding UTF-8 -cp "%CLASSPATH%" -d out -sourcepath src\main\java src\main\java\com\hospital\Main.java

if errorlevel 1 (
    echo [ERROR] Compilation failed. Fix the errors above and try again.
    pause
    exit /b 1
)

echo [INFO] Compilation successful!
echo.

REM ---- Copy config.properties to out\ ---
copy /Y config.properties out\config.properties >nul

REM ---- Run ---------------------------------------------------
echo [INFO] Starting Hospital Management System...
echo ============================================================
java -cp "%CLASSPATH%" com.hospital.Main

echo.
echo ============================================================
echo [INFO] Application exited.
pause
