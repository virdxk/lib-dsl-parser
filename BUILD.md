# Инструкции по сборке и запуску

## Java сервер

### Сборка
```bash
cd java-server
mvn clean package
```

### Запуск
```bash
java -jar target/library-server-1.0-SNAPSHOT.jar
```

Или используя Maven:
```bash
mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
```

## Java клиент

### Сборка
```bash
cd java-client
mvn clean package
```

### Запуск
```bash
java -jar target/library-client-1.0-SNAPSHOT.jar
```

Или используя Maven:
```bash
mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
```

## C++ сервер

### Сборка (Linux/macOS)
```bash
cd cpp-server
mkdir -p build
cd build
cmake ..
make
```

### Запуск (Linux/macOS)
```bash
./library_server
```

### Сборка (Windows)
```bash
cd cpp-server
mkdir build
cd build
cmake .. -G "Visual Studio 16 2019"
cmake --build . --config Release
```

### Запуск (Windows)
```bash
Release\library_server.exe
```

## C++ клиент

### Сборка (Linux/macOS)
```bash
cd cpp-client
mkdir -p build
cd build
cmake ..
make
```

### Запуск (Linux/macOS)
```bash
./library_client
```

### Сборка (Windows)
```bash
cd cpp-client
mkdir build
cd build
cmake .. -G "Visual Studio 16 2019"
cmake --build . --config Release
```

### Запуск (Windows)
```bash
Release\library_client.exe
```

## Примеры использования

### Пример 1: Java сервер + Java клиент

**Терминал 1 (сервер):**
```bash
cd java-server
mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
```

**Терминал 2 (клиент):**
```bash
cd java-client
mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
```

### Пример 2: Java сервер + C++ клиент

**Терминал 1 (сервер):**
```bash
cd java-server
mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
```

**Терминал 2 (клиент):**
```bash
cd cpp-client/build
./library_client
```

### Пример 3: C++ сервер + Java клиент

**Терминал 1 (сервер):**
```bash
cd cpp-server/build
./library_server
```

**Терминал 2 (клиент):**
```bash
cd java-client
mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
```

### Пример 4: C++ сервер + C++ клиент

**Терминал 1 (сервер):**
```bash
cd cpp-server/build
./library_server
```

**Терминал 2 (клиент):**
```bash
cd cpp-client/build
./library_client
```

## Команды клиента

После подключения к серверу, вы можете использовать следующие команды:

```
ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
REGISTER_READER|Ivan Petrov|ivan@example.com
BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
RETURN|978-0-452-28423-4|ivan@example.com|2025-01-20
LIST_OVERDUE
GET_BOOK|978-0-452-28423-4
GET_READER|ivan@example.com
LIST_BOOKS
LIST_READERS
```

## Требования

### Java
- Java 11 или выше
- Maven 3.6 или выше

### C++
- C++11 или выше
- CMake 3.10 или выше
- Компилятор с поддержкой C++11 (GCC, Clang, MSVC)

## Устранение неполадок

### Порт 8888 уже занят
Если порт 8888 уже занят, измените значение `PORT` в файле сервера:
- Java: `java-server/src/main/java/com/library/LibraryServer.java`
- C++: `cpp-server/src/LibraryServer.cpp`

### Ошибки компиляции C++
Убедитесь, что:
- CMake установлен и доступен в PATH
- Компилятор C++ установлен (GCC, Clang, или MSVC)
- Все зависимости установлены

### Ошибки компиляции Java
Убедитесь, что:
- Java JDK 11 или выше установлен
- Maven установлен и доступен в PATH
- Переменная `JAVA_HOME` установлена правильно

