# Сервис учета книг, читателей и авторов

Проект реализует сервис управления библиотекой с поддержкой учета книг, читателей, авторов и записей об аренде. Проект включает реализацию сервера и клиента на Java и C++ с использованием технологии CORBA для распределенного взаимодействия.

## Запуск через Docker Compose

### Требования

- Docker
- Docker Compose

### Запуск всех компонентов

Для запуска всех серверов и клиентов:

```bash
docker-compose up --build
```

### Запуск отдельных компонентов

#### Java сервер и клиент

```bash
# Запуск Java сервера
docker-compose up --build java-server

# Запуск Java клиента (в другом терминале)
docker-compose up --build java-client
```

#### C++ сервер и клиент

```bash
# Запуск C++ сервера
docker-compose up --build cpp-server

# Запуск C++ клиента (в другом терминале)
docker-compose up --build cpp-client
```

### Остановка

```bash
docker-compose down
```

### Просмотр логов

```bash
# Логи всех сервисов
docker-compose logs -f

# Логи конкретного сервиса
docker-compose logs -f java-server
docker-compose logs -f java-client
docker-compose logs -f cpp-server
docker-compose logs -f cpp-client
```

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

### GET_BOOK
Получение информации о книге по ISBN.

**Формат:** `GET_BOOK|isbn`

### GET_READER
Получение информации о читателе по email.

**Формат:** `GET_READER|email`

### LIST_BOOKS
Получение списка всех книг.

**Формат:** `LIST_BOOKS`

### LIST_READERS
Получение списка всех читателей.

**Формат:** `LIST_READERS`

## Пример использования

1. Запустите сервер:
```bash
docker-compose up --build java-server
```

2. В другом терминале запустите клиент:
```bash
docker-compose up --build java-client
```

3. В клиенте выполните команды:
```
> ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
Server: OK|Book added: 978-0-452-28423-4

> REGISTER_READER|Ivan Petrov|ivan@example.com
Server: OK|Reader registered: ivan@example.com

> BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
Server: OK|Book borrowed: 978-0-452-28423-4
```

## Структура проекта

```
lib-dsl-parser/
├── idl/
│   └── Library.idl              # IDL определение интерфейсов
├── java-server/                 # Java сервер
├── java-client/                 # Java клиент
├── cpp-server/                  # C++ сервер
├── cpp-client/                  # C++ клиент
├── docker-compose.yml           # Конфигурация Docker Compose
└── README.md                    # Этот файл
```
