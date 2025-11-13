#!/bin/bash

# Скрипт для установки JDK 8 с поддержкой CORBA

# Не используем set -e, чтобы обработать ошибки установки
set +e

echo "========================================="
echo "JDK 8 Installation Script"
echo "========================================="
echo ""

# Проверка наличия Homebrew
if ! command -v brew &> /dev/null; then
    echo "ERROR: Homebrew not found. Please install Homebrew first:"
    echo "  /bin/bash -c \"\$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)\""
    exit 1
fi

echo "Installing Temurin JDK 8 (with CORBA support)..."
echo ""

# Проверка архитектуры
ARCH=$(uname -m)
if [ "$ARCH" = "arm64" ]; then
    echo "WARNING: You are using Apple Silicon (ARM64)."
    echo "JDK 8 for macOS is only available for Intel architecture."
    echo "You will need Rosetta 2 to run JDK 8."
    echo ""
    echo "Checking for Rosetta 2..."
    # Проверка установки Rosetta 2 (проверяем наличие файлов)
    if [ -d "/Library/Apple/usr/libexec/oah" ] || [ -f "/usr/libexec/rosetta/oahd" ] || [ -d "/usr/libexec/rosetta" ]; then
        echo "✓ Rosetta 2 is already installed."
    else
        echo "Rosetta 2 is not installed."
        echo ""
        echo "To install Rosetta 2, run:"
        echo "  softwareupdate --install-rosetta --agree-to-license"
        echo ""
        echo "After installing Rosetta 2, run this script again."
        exit 1
    fi
    echo ""
fi

# Установка Temurin JDK 8
echo "Installing JDK 8 (this may require your password)..."
if brew install --cask temurin@8; then
    echo ""
    echo "✓ JDK 8 installed successfully!"
    echo ""
else
    echo ""
    echo "ERROR: Failed to install JDK 8."
    echo "Please check the error messages above and try again."
    echo ""
    echo "You can also try installing manually:"
    echo "  brew install --cask temurin@8"
    exit 1
fi

# Поиск установленного JDK 8
JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")

if [ -z "$JDK8_PATH" ]; then
    echo "WARNING: Could not automatically find JDK 8 path."
    echo "Please set JAVA_HOME manually:"
    echo "  export JAVA_HOME=\$(/usr/libexec/java_home -v 1.8)"
    echo ""
    echo "Or find it manually:"
    echo "  ls -la /Library/Java/JavaVirtualMachines/"
else
    echo "JDK 8 found at: $JDK8_PATH"
    echo ""
    echo "To use JDK 8, run:"
    echo "  export JAVA_HOME=$JDK8_PATH"
    echo "  export PATH=\$JAVA_HOME/bin:\$PATH"
    echo ""
    echo "To make it permanent, add to ~/.zshrc or ~/.bash_profile:"
    echo "  export JAVA_HOME=$JDK8_PATH"
    echo "  export PATH=\$JAVA_HOME/bin:\$PATH"
    echo ""
fi

# Проверка idlj
echo "Checking for idlj..."
if command -v idlj &> /dev/null; then
    echo "✓ idlj found: $(which idlj)"
    idlj -version 2>&1 | head -1
else
    echo "WARNING: idlj not found in PATH."
    echo "Make sure JAVA_HOME is set correctly and PATH includes \$JAVA_HOME/bin"
    echo ""
    if [ ! -z "$JDK8_PATH" ]; then
        if [ -f "$JDK8_PATH/bin/idlj" ]; then
            echo "idlj exists at: $JDK8_PATH/bin/idlj"
            echo "Add to PATH: export PATH=$JDK8_PATH/bin:\$PATH"
        fi
    fi
fi

echo ""
echo "========================================="
echo "Installation complete!"
echo "========================================="
echo ""
echo "Next steps:"
echo "1. Set JAVA_HOME to JDK 8:"
echo "   export JAVA_HOME=\$(/usr/libexec/java_home -v 1.8)"
echo ""
echo "2. Add to PATH:"
echo "   export PATH=\$JAVA_HOME/bin:\$PATH"
echo ""
echo "3. Verify installation:"
echo "   java -version"
echo "   idlj -version"
echo ""
echo "4. Run the project:"
echo "   ./start.sh java-server"
echo ""

