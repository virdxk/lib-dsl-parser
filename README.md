# Подробнейшая инструкция по запуску и тд

Проект реализует сервис управления библиотекой с поддержкой учета книг, читателей, авторов и записей об аренде. Проект включает реализацию сервера и клиента на Java и C++ с использованием технологии CORBA для распределенного взаимодействия.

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

### Остановка

```bash
docker-compose down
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