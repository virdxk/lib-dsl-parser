# Сервис учета книг, читателей и авторов

Проект реализует сервис управления библиотекой с поддержкой учета книг, читателей, авторов и записей об аренде. Проект включает реализацию сервера и клиента на Java и C++.

## Описание проекта

Сервис позволяет:
- Управлять книгами (добавление, просмотр)
- Управлять авторами (ФИО, страна)
- Управлять читателями (ФИО, email)
- Управлять записями об аренде книг (кто взял, когда, срок возврата)
- Получать информацию о просроченных возвратах

## Сущности

### Book (Книга)
- Название
- Год издания
- ISBN
- Жанр (Genre)
- Автор (Author)

### Author (Автор)
- ФИО
- Страна

### Reader (Читатель)
- ФИО
- Email

### BorrowRecord (Запись об аренде)
- ISBN книги
- Имя читателя
- Дата выдачи
- Срок возврата
- Дата возврата (если возвращена)

### Genre (Жанр)
- FICTION
- SCIENCE
- HISTORY
- BIOGRAPHY
- FANTASY
- MYSTERY
- ROMANCE
- OTHER

## Структура проекта

```
lib-dsl-parser/
├── java-server/           # Java сервер
│   ├── src/main/java/com/library/
│   │   ├── Book.java
│   │   ├── Author.java
│   │   ├── Reader.java
│   │   ├── BorrowRecord.java
│   │   ├── Genre.java
│   │   ├── LibraryService.java
│   │   └── LibraryServer.java
│   └── pom.xml
├── java-client/           # Java клиент
│   ├── src/main/java/com/library/
│   │   └── LibraryClient.java
│   └── pom.xml
├── cpp-server/            # C++ сервер
│   ├── include/
│   │   ├── Book.h
│   │   ├── Author.h
│   │   ├── Reader.h
│   │   ├── BorrowRecord.h
│   │   ├── Genre.h
│   │   └── LibraryService.h
│   ├── src/
│   │   ├── Book.cpp
│   │   ├── Author.cpp
│   │   ├── Reader.cpp
│   │   ├── BorrowRecord.cpp
│   │   ├── LibraryService.cpp
│   │   └── LibraryServer.cpp
│   └── CMakeLists.txt
├── cpp-client/            # C++ клиент
│   ├── src/
│   │   └── LibraryClient.cpp
│   └── CMakeLists.txt
└── README.md
```

## Требования

### Java
- **Java 8-10** (с встроенной поддержкой CORBA) - требуется для работы с CORBA
- Maven 3.6 или выше
- Компилятор `idlj` (входит в JDK 8-10)

**⚠️ Важно:** В Java 11+ CORBA был удален из JDK. Для работы с CORBA необходимо использовать JDK 8-10.

**Если у вас Java 11+:**
- **Быстрая установка (macOS):** `./install-jdk8.sh`
- **Переключение на JDK 8:** `source switch-to-jdk8.sh`
- **Подробные инструкции:** см. [CORBA_SETUP.md](CORBA_SETUP.md)
- Или используйте альтернативную реализацию CORBA
- Или переключитесь на другую технологию (gRPC, REST API)

### C++
- C++11 или выше
- CMake 3.10 или выше
- Компилятор с поддержкой C++11 (GCC, Clang, MSVC)
- **omniORB4** библиотека и компилятор `omniidl`

### Установка зависимостей

#### macOS
```bash
# Установка omniORB
brew install omniorb

# Проверка установки
omniidl --version
```

#### Ubuntu/Debian
```bash
# Установка omniORB
sudo apt-get update
sudo apt-get install libomniorb4-dev omniorb-idl

# Проверка установки
omniidl --version
```

#### Windows
- Скачайте omniORB с официального сайта: http://omniorb.sourceforge.net/
- Установите и добавьте в PATH

**Для Java CORBA:**
- См. подробные инструкции в [CORBA_SETUP.md](CORBA_SETUP.md)
- Требуется JDK 8-10 для работы с `idlj`

## Протокол взаимодействия

Проект использует **CORBA (Common Object Request Broker Architecture)** для связи между клиентом и сервером. CORBA обеспечивает распределенную объектную архитектуру с типобезопасными вызовами удаленных методов.

### Основные компоненты

- **IDL (Interface Definition Language)** - определение интерфейсов в файле `idl/Library.idl`
- **ORB (Object Request Broker)** - посредник для вызова удаленных методов (порт 1050)
- **IIOP/GIOP** - протокол обмена данными поверх TCP/IP
- **IOR (Interoperable Object Reference)** - уникальная ссылка на удаленный объект

### Преимущества CORBA

- ✅ Языковая независимость: Java клиент может работать с C++ сервером
- ✅ Платформенная независимость
- ✅ Строгая типизация через IDL
- ✅ Стандартизация OMG

Подробное описание архитектуры CORBA см. в файле [CORBA_CONNECTION.md](CORBA_CONNECTION.md).

## Команды клиента

Клиент поддерживает текстовый интерфейс для удобства использования. Команды преобразуются в вызовы CORBA методов.

### ADD_BOOK
Добавление книги в библиотеку.

**Формат:** `ADD_BOOK|title|year|isbn|genre|authorName|authorCountry`

**Пример:**
```
ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
```

### REGISTER_READER
Регистрация нового читателя.

**Формат:** `REGISTER_READER|fullName|email`

**Пример:**
```
REGISTER_READER|Ivan Petrov|ivan@example.com
```

### BORROW
Выдача книги читателю.

**Формат:** `BORROW|isbn|readerEmail|borrowDate|returnDueDate`

**Пример:**
```
BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
```

### RETURN
Возврат книги.

**Формат:** `RETURN|isbn|readerEmail|returnDate`

**Пример:**
```
RETURN|978-0-452-28423-4|ivan@example.com|2025-01-20
```

### LIST_OVERDUE
Получение списка просроченных возвратов.

**Формат:** `LIST_OVERDUE`

**Пример:**
```
LIST_OVERDUE
```

### GET_BOOK
Получение информации о книге по ISBN.

**Формат:** `GET_BOOK|isbn`

**Пример:**
```
GET_BOOK|978-0-452-28423-4
```

### GET_READER
Получение информации о читателе по email.

**Формат:** `GET_READER|email`

**Пример:**
```
GET_READER|ivan@example.com
```

### LIST_BOOKS
Получение списка всех книг.

**Формат:** `LIST_BOOKS`

**Пример:**
```
LIST_BOOKS
```

### LIST_READERS
Получение списка всех читателей.

**Формат:** `LIST_READERS`

**Пример:**
```
LIST_READERS
```

## Запуск

### Быстрый запуск

Используйте скрипт `start.sh` для запуска компонентов:

```bash
# Запуск сервера
./start.sh java-server

# Запуск клиента
./start.sh java-client

# Запуск C++ сервера
./start.sh cpp-server

# Запуск C++ клиента
./start.sh cpp-client
```

**Примечание:** Если у вас Java 11+, сначала установите JDK 8:
```bash
./install-jdk8.sh  # или: brew install --cask temurin@8
source switch-to-jdk8.sh
```

### Java сервер

1. Убедитесь, что установлен JDK 8-10 (см. [CORBA_SETUP.md](CORBA_SETUP.md))

2. Перейдите в директорию `java-server`:
```bash
cd java-server
```

3. Скомпилируйте проект:
```bash
mvn clean compile
```

4. Запустите сервер:
```bash
mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
```

Или соберите JAR и запустите:
```bash
mvn clean package
java -jar target/library-server-1.0-SNAPSHOT.jar
```

### Java клиент

1. Убедитесь, что установлен JDK 8-10 и сервер запущен

2. Перейдите в директорию `java-client`:
```bash
cd java-client
```

3. Убедитесь, что файл `LibraryService.ior` существует (он создается сервером):
```bash
# Если сервер запущен в другой директории, скопируйте IOR файл
cp ../java-server/LibraryService.ior .
```

4. Скомпилируйте проект:
```bash
mvn clean compile
```

5. Запустите клиент:
```bash
mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
```

Или соберите JAR и запустите:
```bash
mvn clean package
java -jar target/library-client-1.0-SNAPSHOT.jar
```

### C++ сервер

1. Перейдите в директорию `cpp-server`:
```bash
cd cpp-server
```

2. Создайте директорию для сборки:
```bash
mkdir build
cd build
```

3. Соберите проект:
```bash
cmake ..
make
```

4. Запустите сервер:
```bash
./library_server
```

### C++ клиент

1. Перейдите в директорию `cpp-client`:
```bash
cd cpp-client
```

2. Создайте директорию для сборки:
```bash
mkdir build
cd build
```

3. Соберите проект:
```bash
cmake ..
make
```

4. Запустите клиент:
```bash
./library_client
```

## Примеры использования

### Пример 1: Добавление книги и читателя

**Сервер (запущен):**
```bash
cd java-server
mvn exec:java -Dexec.mainClass="com.library.LibraryServer"
```

**Клиент:**
```bash
cd java-client
mvn exec:java -Dexec.mainClass="com.library.LibraryClient"
```

**Команды в клиенте:**
```
> ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
Server: OK|Book added: 978-0-452-28423-4

> REGISTER_READER|Ivan Petrov|ivan@example.com
Server: OK|Reader registered: ivan@example.com

> BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
Server: OK|Book borrowed: 978-0-452-28423-4

> RETURN|978-0-452-28423-4|ivan@example.com|2025-01-20
Server: OK|Book returned: 978-0-452-28423-4
```

### Пример 2: Использование C++ клиента с Java сервером (CORBA)

**Сервер (Java):**
```bash
cd java-server
mvn clean compile exec:java -Dexec.mainClass="com.library.LibraryServer"
```

**Клиент (C++):**
```bash
cd cpp-client/build
cmake ..
make
./library_client
```

Благодаря CORBA, клиенты и серверы на разных языках могут работать вместе через стандартный протокол IIOP.

## Особенности реализации

### CORBA Архитектура
- Использование IDL для определения интерфейсов
- Генерация stub и skeleton из IDL
- ORB для маршрутизации вызовов
- IOR для идентификации удаленных объектов
- Поддержка кросс-языкового взаимодействия

### Java сервер
- Реализация через наследование от `LibraryServicePOA`
- Использование POA (Portable Object Adapter) для активации объектов
- Генерация IOR и сохранение в файл
- Обработка CORBA исключений

### C++ сервер
- Реализация через наследование от `POA_Library::LibraryService`
- Использование omniORB для CORBA реализации
- Потокобезопасность через мьютексы
- Кроссплатформенность (Windows, Linux, macOS)

### Клиенты
- Интерактивный режим работы
- Чтение IOR из файла для подключения
- Поддержка всех команд сервера
- Обработка CORBA исключений
- Простой текстовый интерфейс

## Архитектура

### CORBA Реализация

1. **Java сервер + Java клиент** - полная реализация на Java с CORBA
2. **C++ сервер + C++ клиент** - полная реализация на C++ с omniORB
3. **Кросс-языковое взаимодействие** - Java клиент ↔ C++ сервер и C++ клиент ↔ Java сервер

Все реализации используют стандартный протокол CORBA/IIOP, что обеспечивает полную совместимость между клиентами и серверами на разных языках программирования.

## Лицензия

Этот проект создан в учебных целях.
