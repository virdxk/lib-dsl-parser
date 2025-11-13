# Docker Compose инструкции

## Запуск всех сервисов

Для запуска всех сервисов (серверы и клиенты) в фоновом режиме:

```bash
docker-compose up --build -d
```

Для запуска в интерактивном режиме (с выводом логов):

```bash
docker-compose up --build
```

## Запуск отдельных сервисов

### Только серверы

```bash
docker-compose up -d java-server cpp-server
```

### Java сервер + Java клиент

```bash
docker-compose up -d java-server
docker-compose run --rm java-client
```

### C++ сервер + C++ клиент

```bash
docker-compose up -d cpp-server
docker-compose run --rm cpp-client
```

## Подключение к клиентам

### Способ 1: Запуск клиента через docker-compose run (рекомендуется)

Этот способ создает новый контейнер для каждого запуска клиента:

```bash
# Запустить Java клиент (подключится к java-server)
docker-compose run --rm java-client

# Запустить C++ клиент (подключится к cpp-server)
docker-compose run --rm cpp-client
```

### Способ 2: Использование docker exec (если клиенты уже запущены)

Если клиенты уже запущены в фоновом режиме:

```bash
# Подключиться к Java клиенту
docker exec -it library-java-client java -jar app.jar

# Подключиться к C++ клиенту
docker exec -it library-cpp-client ./library_client
```

**Примечание:** Для отключения от клиента без остановки контейнера используйте: `Ctrl+P, Ctrl+Q` (только для `docker attach`, не работает с `docker exec`)

## Просмотр логов

```bash
# Все логи
docker-compose logs -f

# Логи конкретного сервиса
docker-compose logs -f java-server
docker-compose logs -f cpp-server
```

## Управление сервисами

### Остановка всех сервисов

```bash
docker-compose down
```

### Остановка без удаления контейнеров

```bash
docker-compose stop
```

### Перезапуск сервисов

```bash
docker-compose restart
```

### Просмотр статуса

```bash
docker-compose ps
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

## Переменные окружения

Клиенты используют переменную окружения `SERVER_HOST` для подключения к серверу:

- Java клиент по умолчанию подключается к `java-server`
- C++ клиент по умолчанию подключается к `cpp-server`

Вы можете изменить хост при запуске:

```bash
docker-compose run --rm -e SERVER_HOST=java-server cpp-client
```

## Устранение неполадок

### Контейнер не запускается

Проверьте логи:
```bash
docker-compose logs <service-name>
```

### Пересборка образов

Если нужно пересобрать образы после изменений в коде:
```bash
docker-compose build --no-cache
docker-compose up -d
```

### Очистка

Удалить все контейнеры, сети и volumes:
```bash
docker-compose down -v
```

Удалить все образы проекта:
```bash
docker-compose down --rmi all
```
