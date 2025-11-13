# Тестовый скрипт для Java клиента и сервера
# Автоматически запускает сервер и клиент с тестовыми данными

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "========================================="
echo "Java Library System - Automated Test"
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
echo "Starting Java server..."
cd java-server

# Проверка наличия JDK 8
JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")
if [ -z "$JDK8_PATH" ]; then
    echo "ERROR: JDK 8 not found. CORBA requires JDK 8-10."
    echo "Please install JDK 8: ./install-jdk8.sh"
    exit 1
fi

# Установка JAVA_HOME для JDK 8
export JAVA_HOME=$JDK8_PATH
export PATH=$JAVA_HOME/bin:$PATH

# Проверяем наличие idlj
if ! command -v idlj &> /dev/null; then
    echo "ERROR: idlj not found. CORBA may not work properly."
    echo "JAVA_HOME: $JAVA_HOME"
    echo "Make sure you have JDK 8-10 with CORBA support"
    exit 1
fi

echo "Using JDK 8: $JAVA_HOME"

# Пытаемся собрать проект
echo "Building server..."
BUILD_OUTPUT=$(mvn clean compile 2>&1)
BUILD_STATUS=$?

if [ $BUILD_STATUS -ne 0 ]; then
    echo "ERROR: Maven build failed"
    echo "$BUILD_OUTPUT" | grep -i "error" | head -10
    echo "Make sure you have JDK 8-10 with CORBA support"
    exit 1
fi

# Фильтруем предупреждения для вывода
echo "$BUILD_OUTPUT" | grep -v "WARNING" | grep -v "sun.misc.Unsafe" || true

# Ждем создания IOR файла
mvn exec:java -Dexec.mainClass="com.library.LibraryServer" > /tmp/library_server.log 2>&1 &
SERVER_PID=$!
cd ..

# Ждем, пока сервер запустится и создаст IOR файл
echo "Waiting for server to start and create IOR file..."
sleep 5

# Проверяем наличие IOR файла
if [ ! -f "java-server/LibraryService.ior" ]; then
    echo "WARNING: IOR file not found. Server may not be running correctly."
    echo "Checking server log..."
    cat /tmp/library_server.log | tail -20
fi

# Проверяем, что сервер запустился
if ! kill -0 $SERVER_PID 2>/dev/null; then
    echo "ERROR: Server failed to start"
    cat /tmp/library_server.log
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
cd java-client

# Проверка наличия JDK 8
JDK8_PATH=$(/usr/libexec/java_home -v 1.8 2>/dev/null || echo "")
if [ -z "$JDK8_PATH" ]; then
    echo "ERROR: JDK 8 not found. CORBA requires JDK 8-10."
    echo "Please install JDK 8: ./install-jdk8.sh"
    exit 1
fi

# Установка JAVA_HOME для JDK 8
export JAVA_HOME=$JDK8_PATH
export PATH=$JAVA_HOME/bin:$PATH

# Копируем IOR файл в директорию клиента, если он существует
if [ -f "../java-server/LibraryService.ior" ]; then
    cp ../java-server/LibraryService.ior . 2>/dev/null || true
fi

# Пытаемся собрать клиент
echo "Building client..."
BUILD_OUTPUT=$(mvn clean compile 2>&1)
BUILD_STATUS=$?

if [ $BUILD_STATUS -ne 0 ]; then
    echo "ERROR: Client build failed"
    echo "$BUILD_OUTPUT" | grep -i "error" | head -10
    exit 1
fi

# Фильтруем предупреждения для вывода
echo "$BUILD_OUTPUT" | grep -v "WARNING" | grep -v "sun.misc.Unsafe" || true

echo "$TEST_INPUT" | mvn exec:java -Dexec.mainClass="com.library.LibraryClient" 2>&1
cd ..

echo ""
echo "----------------------------------------"
echo "Test completed!"
echo ""
echo "Server log (last 20 lines):"
echo "----------------------------------------"
tail -20 /tmp/library_server.log || true

