@echo off
REM Скрипт для запуска сервисов через Docker Compose
REM Использование: .\start.bat [java-server|cpp-server|java-client|cpp-client]

setlocal enabledelayedexpansion

if "%1"=="" (
    echo Usage: .\start.bat [java-server^|cpp-server^|java-client^|cpp-client]
    exit /b 1
)

set SERVICE=%1

REM Проверяем, установлен ли Docker
docker --version >nul 2>&1
set DOCKER_ERROR=!errorlevel!
if !DOCKER_ERROR! neq 0 (
    echo ERROR: Docker is not installed or not in PATH
    echo Please make sure Docker Desktop is installed and running.
    exit /b 1
)

REM Проверяем, установлен ли Docker Compose
docker compose version >nul 2>&1
if !errorlevel! neq 0 (
    echo ERROR: Docker Compose is not installed or not available
    exit /b 1
)

REM Определяем действие в зависимости от сервиса
if "%SERVICE%"=="java-server" (
    echo Starting Java server...
    docker compose up java-server
) else if "%SERVICE%"=="cpp-server" (
    echo Starting C++ server...
    docker compose up cpp-server
) else if "%SERVICE%"=="java-client" (
    echo Starting Java client...
    docker compose up java-client
) else if "%SERVICE%"=="cpp-client" (
    echo Starting C++ client...
    docker compose up cpp-client
) else (
    echo ERROR: Unknown service '%SERVICE%'
    echo Available services: java-server, cpp-server, java-client, cpp-client
    exit /b 1
)

endlocal

