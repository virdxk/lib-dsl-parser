#!/bin/bash

# Скрипт для переключения на JDK 8

echo "Switching to JDK 8..."

# Поиск JDK 8
JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")

if [ -z "$JDK8_PATH" ]; then
    echo "ERROR: JDK 8 not found."
    echo ""
    echo "Please install JDK 8 first:"
    echo "  ./install-jdk8.sh"
    echo "  # или"
    echo "  brew install --cask temurin8"
    exit 1
fi

echo "JDK 8 found at: $JDK8_PATH"
echo ""

# Установка переменных окружения
export JAVA_HOME=$JDK8_PATH
export PATH=$JAVA_HOME/bin:$PATH

echo "JAVA_HOME set to: $JAVA_HOME"
echo ""

# Проверка
echo "Java version:"
java -version

echo ""
echo "Checking idlj:"
if command -v idlj &> /dev/null; then
    echo "✓ idlj found: $(which idlj)"
    idlj -version 2>&1 | head -1
else
    echo "✗ idlj not found in PATH"
    echo "  Try: export PATH=\$JAVA_HOME/bin:\$PATH"
    exit 1
fi

echo ""
echo "JDK 8 is now active in this terminal session."
echo ""
echo "To make it permanent, add to ~/.zshrc or ~/.bash_profile:"
echo "  export JAVA_HOME=\$(/usr/libexec/java_home -v 1.8)"
echo "  export PATH=\$JAVA_HOME/bin:\$PATH"
echo ""

