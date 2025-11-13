@echo off
setlocal enabledelayedexpansion

REM Универсальный тестовый скрипт
REM Запускает тесты для Java и C++ версий

echo =========================================
echo Library System - All Tests
echo =========================================
echo.

cd /d "%~dp0"

set FAILED=0

REM Запускаем Java тест
echo.
echo =========================================
echo Running: Java Test
echo =========================================
echo.
if exist test-java.bat (
    call test-java.bat
    if errorlevel 1 (
        set FAILED=1
        echo.
        echo [FAILED] Java Test
    ) else (
        echo.
        echo [PASSED] Java Test
    )
) else (
    echo [ERROR] Test script not found: test-java.bat
    set FAILED=1
)

timeout /t 2 /nobreak >nul

REM Запускаем C++ тест
echo.
echo =========================================
echo Running: C++ Test
echo =========================================
echo.
if exist test-cpp.bat (
    call test-cpp.bat
    if errorlevel 1 (
        set FAILED=1
        echo.
        echo [FAILED] C++ Test
    ) else (
        echo.
        echo [PASSED] C++ Test
    )
) else (
    echo [ERROR] Test script not found: test-cpp.bat
    set FAILED=1
)

echo.
echo =========================================
echo Test Summary
echo =========================================
if %FAILED%==0 (
    echo [SUCCESS] All tests passed!
    exit /b 0
) else (
    echo [FAILURE] Some tests failed
    exit /b 1
)

endlocal

