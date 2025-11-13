# Универсальный тестовый скрипт
# Запускает тесты для Java и C++ версий

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "========================================="
echo "Library System - All Tests"
echo "========================================="
echo ""

# Функция для запуска теста
run_test() {
    local test_name=$1
    local test_script=$2
    
    echo ""
    echo "========================================="
    echo "Running: $test_name"
    echo "========================================="
    echo ""
    
    if [ -f "$test_script" ]; then
        bash "$test_script"
        if [ $? -eq 0 ]; then
            echo ""
            echo "✓ $test_name: PASSED"
        else
            echo ""
            echo "✗ $test_name: FAILED"
            return 1
        fi
    else
        echo "✗ Test script not found: $test_script"
        return 1
    fi
    
    # Небольшая пауза между тестами
    sleep 2
}

# Запускаем тесты
FAILED=0

run_test "Java Test" "test-java.sh" || FAILED=1
run_test "C++ Test" "test-cpp.sh" || FAILED=1

echo ""
echo "========================================="
echo "Test Summary"
echo "========================================="
if [ $FAILED -eq 0 ]; then
    echo "✓ All tests passed!"
    exit 0
else
    echo "✗ Some tests failed"
    exit 1
fi

