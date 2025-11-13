# Тестовый скрипт для C++ клиента и сервера
# Автоматически запускает сервер и клиент с тестовыми данными

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "========================================="
echo "C++ Library System - Automated Test"
echo "========================================="
echo ""

# Функция для очистки при выходе
cleanup() {
    echo ""
    echo "Cleaning up..."
    if [ ! -z "$SERVER_PID" ]; then
        echo "Stopping server (PID: $SERVER_PID)..."
        kill $SERVER_PID 2>/dev/null || true
        wait $SERVER_PID 2>/dev/null || true
    fi
    exit 0
}

trap cleanup SIGINT SIGTERM EXIT

# Запускаем сервер в фоне
echo "Starting C++ server..."
cd cpp-server

# Используем CMake для сборки с CORBA
if [ ! -d "build" ]; then
    mkdir -p build
fi

cd build
if [ ! -f "Makefile" ]; then
    echo "Configuring CMake..."
    cmake .. > /dev/null 2>&1 || {
        echo "ERROR: CMake configuration failed. Make sure omniORB4 is installed."
        echo "On macOS: brew install omniorb"
        echo "On Ubuntu: sudo apt-get install libomniorb4-dev"
        exit 1
    }
fi

echo "Building server..."
make > /dev/null 2>&1 || {
    echo "ERROR: Build failed. Make sure omniORB4 is installed."
    exit 1
}

cd ..
./build/library_server > /tmp/library_server_cpp.log 2>&1 &
SERVER_PID=$!
cd ..

# Ждем, пока сервер запустится и создаст IOR файл
echo "Waiting for server to start and create IOR file..."
sleep 5

# Проверяем наличие IOR файла
if [ ! -f "cpp-server/LibraryService.ior" ]; then
    echo "WARNING: IOR file not found. Server may not be running correctly."
    echo "Checking server log..."
    cat /tmp/library_server_cpp.log | tail -20
fi

# Проверяем, что сервер запустился
if ! kill -0 $SERVER_PID 2>/dev/null; then
    echo "ERROR: Server failed to start"
    cat /tmp/library_server_cpp.log
    exit 1
fi

echo "Server started (PID: $SERVER_PID)"
echo ""

# Создаем файл с тестовыми командами
TEST_INPUT=$(cat <<'EOF'
ADD_BOOK|Война и мир|1869|978-5-17-123456-7|FICTION|Лев Толстой|Россия
ADD_BOOK|1984|1949|978-5-17-123457-8|FICTION|Джордж Оруэлл|Великобритания
ADD_BOOK|Краткая история времени|1988|978-5-17-123458-9|SCIENCE|Стивен Хокинг|Великобритания
REGISTER_READER|Иван Иванов|ivan@example.com
REGISTER_READER|Мария Петрова|maria@example.com
GET_BOOK|978-5-17-123456-7
GET_READER|ivan@example.com
BORROW|978-5-17-123456-7|ivan@example.com|2024-01-15|2024-02-15
BORROW|978-5-17-123457-8|maria@example.com|2024-01-10|2024-01-20
GET_BOOK|978-5-17-123456-7
LIST_OVERDUE
RETURN|978-5-17-123456-7|ivan@example.com|2024-01-25
GET_BOOK|978-5-17-123456-7
LIST_OVERDUE
exit
EOF
)

echo "Running test commands..."
echo "----------------------------------------"
echo ""

# Запускаем клиент с тестовыми данными
cd cpp-client

# Копируем IOR файл в директорию клиента, если он существует
if [ -f "../cpp-server/LibraryService.ior" ]; then
    cp ../cpp-server/LibraryService.ior . 2>/dev/null || true
fi

# Используем CMake для сборки с CORBA
if [ ! -d "build" ]; then
    mkdir -p build
fi

cd build
if [ ! -f "Makefile" ]; then
    echo "Configuring CMake for client..."
    cmake .. > /dev/null 2>&1 || {
        echo "ERROR: CMake configuration failed for client."
        exit 1
    }
fi

echo "Building client..."
make > /dev/null 2>&1 || {
    echo "ERROR: Client build failed."
    exit 1
}

cd ..
echo "$TEST_INPUT" | ./build/library_client 2>&1
cd ..

echo ""
echo "----------------------------------------"
echo "Test completed!"
echo ""
echo "Server log (last 20 lines):"
echo "----------------------------------------"
tail -20 /tmp/library_server_cpp.log || true

