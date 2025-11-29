# ИНСТРУКЦИЯ ПО ЗАПУСКУ

## java-server
```bash
# компиляция
cd java-server
mvn clean package

# запуск
java -jar target/library-server-1.0.jar
```

## java-client
```bash
# компиляция
cd java-client
mvn clean package

# запуск
java -jar target/library-client-1.0.jar
```

## cpp-server
```bash
# компиляция
cd cpp-server/build
cmake ..
cmake --build .

# запуск
./library_server
```

## cpp-client
```bash
# компиляция
cd cpp-client/build
cmake ..
cmake --build .

# запуск
./library_client
```

## тестовые данные для ввода

### добавить книгу
```
ADD_BOOK|1984|1949|978-0-452-28423-4|FICTION|George Orwell|UK
```

### регистрация читателя
```
REGISTER_READER|Ivan Petrov|ivan@example.com
```

### выдача книги читателю
```
BORROW|978-0-452-28423-4|ivan@example.com|2025-01-15|2025-02-15
```

### возврат книги
```
RETURN|978-0-452-28423-4|ivan@example.com|2025-01-20
```

### получение списка просроченных возвратов
```
LIST_OVERDUE
```

### получение информации о книге по ISBN
```
GET_BOOK|isbn
```

### получение информации о читателе по email
```
GET_READER|email
```

### получение списка всех книг
```
LIST_BOOKS
```

### получение списка всех чмтателей
```
LIST_READERS
```

## пример использования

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

# установка необходимых утилит и тп

## шаг 1 - запуск wsl и клонирование проекта
```pwsh
# переход на подсистему (похуй где пишем)
PS C:\\Users\user\geyporno> wsl
```

```bash
# заново клонируем проект с лабой
git clone <наша пиздатая лаба>
```

## шаг 2 - установка ёбаных утилит