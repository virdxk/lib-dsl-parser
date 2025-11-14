#!/bin/sh

# Скрипт для запуска сервиса внутри Docker контейнера
# Автоматически определяет тип сервиса по наличию файлов

if [ -f "/app/library_server" ]; then
    echo "Starting C++ server..."
    exec ./library_server
elif [ -f "/app/library_client" ]; then
    echo "Starting C++ client..."
    exec ./library_client
elif [ -f "/app/app.jar" ]; then
    # Проверяем переменную окружения для определения типа Java сервиса
    if [ -n "$ORB_HOST" ]; then
        echo "Starting Java server..."
    else
        echo "Starting Java client..."
    fi
    exec java -jar app.jar
else
    echo "ERROR: Cannot determine service type. No executable found."
    echo "Available files in /app:"
    ls -la /app
    exit 1
fi

