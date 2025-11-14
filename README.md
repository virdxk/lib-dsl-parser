# Сервис учета книг, читателей и авторов

# Запуск скрипта внутри контейнера
docker exec -it library-java-server /app/start.sh
docker exec -it library-java-client /app/start.sh
docker exec -it library-cpp-server /app/start.sh
docker exec -it library-cpp-client /app/start.sh

Проект реализует сервис управления библиотекой с поддержкой учета книг, читателей, авторов и записей об аренде. Проект включает реализацию сервера и клиента на Java и C++ с использованием технологии CORBA для распределенного взаимодействия.

## ⚠️ Важно: Автоматический запуск сервисов

**Серверы и клиенты запускаются автоматически** при использовании `docker-compose up`. Не запускайте `/app/start.sh` вручную внутри контейнеров, если сервис уже работает - это приведет к ошибке "Address already in use".

**Если нужно перезапустить сервис:**
```bash
# Перезапуск контейнера (рекомендуется)
docker restart library-java-server

# Или через docker-compose
docker-compose restart java-server
```

**Ручной запуск нужен только если:**
- Контейнер запущен, но процесс внутри остановился
- Вы хотите запустить сервис в контейнере, который был создан без автоматического запуска

## Запуск через Docker Compose

### Требования

- Docker
- Docker Compose

### Запуск всех компонентов

Для запуска всех серверов и клиентов:

```bash
docker-compose up --build
```

**Примечание:** Если при сборке возникает ошибка "failed to execute bake: read |0: file already closed", используйте:

```bash
DOCKER_BUILDKIT=0 docker-compose build
DOCKER_BUILDKIT=0 docker-compose up
```

Это отключает BuildKit и использует классический Docker builder, что решает проблему с bake в Docker Compose v2.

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

### Способ 1: Интерактивный режим (рекомендуется)

1. Запустите сервер:
```bash
docker-compose up --build java-server
```

2. В другом терминале запустите клиент в интерактивном режиме:
```bash
docker-compose up --build java-client
```

3. Клиент автоматически подключится к серверу и выведет приглашение. Введите команды напрямую:
```
> ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
Server: OK|Book added: 978-0-452-28423-4

> REGISTER_READER|Ivan Petrov|ivan@example.com
Server: OK|Reader registered: ivan@example.com

> BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
Server: OK|Book borrowed: 978-0-452-28423-4

> LIST_BOOKS
Server: OK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK;

> exit
```

### Способ 2: Подключение к запущенному контейнеру

#### Java клиент

1. Запустите сервер и клиент в фоновом режиме:
```bash
docker-compose up -d java-server java-client
```

2. Подключитесь к контейнеру клиента:
```bash
docker exec -it library-java-client java -jar app.jar
```

#### C++ клиент

1. Запустите сервер и клиент в фоновом режиме:
```bash
docker-compose up -d cpp-server cpp-client
```

2. Подключитесь к контейнеру клиента:
```bash
docker exec -it library-cpp-client ./library_client
```

### Способ 3: Передача команд через stdin

Если у вас есть файл с командами (`test-input.txt`), можно передать их клиенту. 

**Важно:** Убедитесь, что в файле только команды без комментариев (строки, начинающиеся с `#`, игнорируются):

```bash
# Фильтруем только команды (пропускаем пустые строки и комментарии)
grep -v '^#' test-input.txt | grep -v '^$' | docker-compose run --rm java-client java -jar app.jar
```

Или создайте файл только с командами:
```bash
# Создайте файл commands.txt только с командами (без комментариев)
ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
REGISTER_READER|Ivan Petrov|ivan@example.com
LIST_BOOKS
exit

# Передайте команды клиенту
cat commands.txt | docker-compose run --rm java-client java -jar app.jar
```

## Подключение клиентов к серверам

Проект поддерживает кросс-платформенное подключение: любой клиент может подключиться к любому серверу. Ниже описаны пошаговые инструкции для всех возможных комбинаций подключений.

### Быстрая справка

| Клиент | Сервер | Команда запуска | Команда подключения |
|--------|--------|-----------------|---------------------|
| Java | Java | `docker-compose up -d java-server java-client` | `docker exec -it library-java-client java -jar app.jar` |
| Java | C++ | `docker-compose up -d cpp-server java-client-cpp` | `docker exec -it library-java-client-cpp java -jar app.jar` |
| C++ | Java | `docker-compose up -d java-server cpp-client-java` | `docker exec -it library-cpp-client-java ./library_client` |
| C++ | C++ | `docker-compose up -d cpp-server cpp-client` | `docker exec -it library-cpp-client ./library_client` |

---

### 1. Java клиент → Java сервер

#### Шаг 1: Запуск сервера

```bash
# Запустить Java сервер в фоновом режиме
docker-compose up -d java-server

# Подождать несколько секунд, пока сервер создаст IOR файл
sleep 5

# Проверить, что сервер запущен и создал IOR файл
docker exec library-java-server ls -la /app/ior/
```

**Ожидаемый результат:** Должен быть файл `LibraryService.ior` в директории `/app/ior/`

#### Шаг 2: Запуск клиента

```bash
# Запустить Java клиент в фоновом режиме
docker-compose up -d java-client

# Подключиться к клиенту в интерактивном режиме
docker exec -it library-java-client java -jar app.jar
```

#### Шаг 3: Использование

После подключения вы увидите приглашение. Введите команды:

```
> ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
Server: OK|Book added: 978-0-452-28423-4

> LIST_BOOKS
Server: OK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK;

> exit
```

**Альтернативный способ (одной командой):**

```bash
# Запустить сервер и клиент одновременно
docker-compose up -d java-server java-client

# Подождать и подключиться
sleep 5
docker exec -it library-java-client java -jar app.jar
```

---

### 2. Java клиент → C++ сервер

#### Шаг 1: Запуск C++ сервера

```bash
# Запустить C++ сервер в фоновом режиме
docker-compose up -d cpp-server

# Подождать несколько секунд, пока сервер создаст IOR файл
sleep 5

# Проверить, что сервер запущен и создал IOR файл
docker exec library-cpp-server ls -la /app/ior/
```

**Ожидаемый результат:** Должен быть файл `LibraryService.ior` в директории `/app/ior/`

#### Шаг 2: Запуск Java клиента

```bash
# Запустить Java клиент, настроенный на подключение к C++ серверу
docker-compose up -d java-client-cpp

# Подключиться к клиенту в интерактивном режиме
docker exec -it library-java-client-cpp java -jar app.jar
```

#### Шаг 3: Использование

После подключения используйте те же команды, что и в предыдущем примере.

**Альтернативный способ (одной командой):**

```bash
# Запустить сервер и клиент одновременно
docker-compose up -d cpp-server java-client-cpp

# Подождать и подключиться
sleep 5
docker exec -it library-java-client-cpp java -jar app.jar
```

---

### 3. C++ клиент → Java сервер

#### Шаг 1: Запуск Java сервера

```bash
# Запустить Java сервер в фоновом режиме
docker-compose up -d java-server

# Подождать несколько секунд, пока сервер создаст IOR файл
sleep 5

# Проверить, что сервер запущен и создал IOR файл
docker exec library-java-server ls -la /app/ior/
```

**Ожидаемый результат:** Должен быть файл `LibraryService.ior` в директории `/app/ior/`

#### Шаг 2: Запуск C++ клиента

```bash
# Запустить C++ клиент, настроенный на подключение к Java серверу
docker-compose up -d cpp-client-java

# Подключиться к клиенту в интерактивном режиме
docker exec -it library-cpp-client-java ./library_client
```

#### Шаг 3: Использование

После подключения используйте те же команды, что и в предыдущих примерах.

**Альтернативный способ (одной командой):**

```bash
# Запустить сервер и клиент одновременно
docker-compose up -d java-server cpp-client-java

# Подождать и подключиться
sleep 5
docker exec -it library-cpp-client-java ./library_client
```

---

### 4. C++ клиент → C++ сервер

#### Шаг 1: Запуск C++ сервера

```bash
# Запустить C++ сервер в фоновом режиме
docker-compose up -d cpp-server

# Подождать несколько секунд, пока сервер создаст IOR файл
sleep 5

# Проверить, что сервер запущен и создал IOR файл
docker exec library-cpp-server ls -la /app/ior/
```

**Ожидаемый результат:** Должен быть файл `LibraryService.ior` в директории `/app/ior/`

#### Шаг 2: Запуск C++ клиента

```bash
# Запустить C++ клиент в фоновом режиме
docker-compose up -d cpp-client

# Подключиться к клиенту в интерактивном режиме
docker exec -it library-cpp-client ./library_client
```

#### Шаг 3: Использование

После подключения используйте те же команды, что и в предыдущих примерах.

**Альтернативный способ (одной командой):**

```bash
# Запустить сервер и клиент одновременно
docker-compose up -d cpp-server cpp-client

# Подождать и подключиться
sleep 5
docker exec -it library-cpp-client ./library_client
```

### Сводная таблица подключений

| Клиент | Сервер | Контейнер клиента | Команда подключения |
|--------|--------|-------------------|---------------------|
| Java | Java | `library-java-client` | `docker exec -it library-java-client java -jar app.jar` |
| Java | C++ | `library-java-client-cpp` | `docker exec -it library-java-client-cpp java -jar app.jar` |
| C++ | Java | `library-cpp-client-java` | `docker exec -it library-cpp-client-java ./library_client` |
| C++ | C++ | `library-cpp-client` | `docker exec -it library-cpp-client ./library_client` |

### Важные замечания

1. **Порядок запуска**: Сначала запустите сервер, затем клиент. Серверу нужно время для создания IOR файла.

2. **Проверка статуса сервера**: Убедитесь, что сервер запущен и создал IOR файл:
   ```bash
   # Для Java сервера
   docker exec library-java-server ls -la /app/ior/
   
   # Для C++ сервера
   docker exec library-cpp-server ls -la /app/ior/
   ```

3. **Переменные окружения**:
   - `SERVER_HOST` - хост сервера (обычно имя контейнера: `java-server` или `cpp-server`)
   - `IOR_FILE` - путь к файлу IOR (должен соответствовать тому, где сервер создает файл)

4. **Тома Docker**: Каждый сервер использует свой том для IOR файла:
   - Java сервер: `ior-shared` → `/app/ior/`
   - C++ сервер: `ior-shared-cpp` → `/app/ior/`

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
