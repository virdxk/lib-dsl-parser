@echo off
setlocal enabledelayedexpansion

REM Тестовый скрипт для C++ клиента и сервера
REM Автоматически запускает сервер и клиент с тестовыми данными

echo =========================================
echo C++ Library System - Automated Test
echo =========================================
echo.

cd /d "%~dp0"

REM Запускаем сервер в фоне
echo Starting C++ server...
cd cpp-server
make >nul 2>&1
start /B "LibraryServer" cmd /c "build\library_server.exe > ..\server.log 2>&1"
cd ..

REM Ждем, пока сервер запустится
echo Waiting for server to start...
timeout /t 3 /nobreak >nul

echo Server started
echo.

REM Создаем файл с тестовыми командами
(
echo ADD_BOOK^|Война и мир^|1869^|978-5-17-123456-7^|FICTION^|Лев Толстой^|Россия
echo ADD_BOOK^|1984^|1949^|978-5-17-123457-8^|FICTION^|Джордж Оруэлл^|Великобритания
echo ADD_BOOK^|Краткая история времени^|1988^|978-5-17-123458-9^|SCIENCE^|Стивен Хокинг^|Великобритания
echo REGISTER_READER^|Иван Иванов^|ivan@example.com
echo REGISTER_READER^|Мария Петрова^|maria@example.com
echo GET_BOOK^|978-5-17-123456-7
echo GET_READER^|ivan@example.com
echo BORROW^|978-5-17-123456-7^|ivan@example.com^|2024-01-15^|2024-02-15
echo BORROW^|978-5-17-123457-8^|maria@example.com^|2024-01-10^|2024-01-20
echo GET_BOOK^|978-5-17-123456-7
echo LIST_OVERDUE
echo RETURN^|978-5-17-123456-7^|ivan@example.com^|2024-01-25
echo GET_BOOK^|978-5-17-123456-7
echo LIST_OVERDUE
echo exit
) > test_input.txt

echo Running test commands...
echo ----------------------------------------
echo.

REM Запускаем клиент с тестовыми данными
cd cpp-client
make >nul 2>&1
type ..\test_input.txt | build\library_client.exe
cd ..

echo.
echo ----------------------------------------
echo Test completed!
echo.

REM Останавливаем сервер
echo Stopping server...
taskkill /FI "WINDOWTITLE eq LibraryServer*" /T /F >nul 2>&1

REM Удаляем временный файл
del test_input.txt >nul 2>&1

echo.
echo Server log (last 20 lines):
echo ----------------------------------------
if exist server.log (
    powershell -Command "Get-Content server.log -Tail 20"
) else (
    echo Server log not found
)

endlocal

