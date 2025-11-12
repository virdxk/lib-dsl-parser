// Комплексный пример: полный сценарий работы библиотеки

// Добавление книги
ADD BOOK "The Adventures of Tom Sawyer"
YEAR 1876
ISBN "978-5-123456-78-9"
GENRE fiction
AUTHOR "Mark Twain" FROM "USA";

// Регистрация читателя
REGISTER READER "John Smith"
EMAIL "john.smith@example.com";

// Выдача книги
BORROW ISBN "978-5-123456-78-9"
TO "John Smith"
ON "2025-10-10"
UNTIL "2025-11-01";

// Проверка просроченных возвратов
LIST OVERDUE;

// Принятие возврата
RETURN ISBN "978-5-123456-78-9"
FROM "John Smith"
DATE "2025-10-15";

