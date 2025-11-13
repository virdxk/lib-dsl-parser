# Docker Compose инструкции

## Запуск всех сервисов

Для запуска всех сервисов (серверы и клиенты) используйте:

```bash
docker-compose up --build
```

## Запуск отдельных сервисов

### Java сервер + Java клиент

```bash
docker-compose up java-server java-client
```

### C++ сервер + C++ клиент

```bash
docker-compose up cpp-server cpp-client
```

### Только серверы

```bash
docker-compose up java-server cpp-server
```

## Подключение к клиентам

После запуска клиентов, вы можете подключиться к ним для ввода команд:

```bash
# Подключиться к Java клиенту
docker attach library-java-client

# Подключиться к C++ клиенту
docker attach library-cpp-client
```

Для отключения от контейнера без его остановки используйте: `Ctrl+P, Ctrl+Q`

## Просмотр логов

```bash
# Все логи
docker-compose logs -f

# Логи конкретного сервиса
docker-compose logs -f java-server
docker-compose logs -f cpp-server
```

## Остановка сервисов

```bash
docker-compose down
```

## Порты

- Java сервер: `localhost:8888`
- C++ сервер: `localhost:8889`

## Примеры команд для клиентов

После подключения к клиенту, вы можете использовать следующие команды:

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

Для выхода из клиента введите: `exit` или `quit`

