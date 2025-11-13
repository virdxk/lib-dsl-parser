# Связь сервера с клиентом через CORBA

## Обзор

Проект использует **CORBA (Common Object Request Broker Architecture)** для связи между клиентом и сервером. CORBA обеспечивает распределенную объектную архитектуру, где клиенты могут вызывать методы удаленных объектов независимо от языка программирования и платформы.

## Архитектура CORBA

### Общая схема

```
┌─────────────┐         IIOP/GIOP          ┌─────────────┐
│   Клиент    │ ──────────────────────────> │   Сервер    │
│   (Stub)    │ <────────────────────────── │  (Skeleton)  │
└─────────────┘      через ORB (порт 1050)  └─────────────┘
      │                                              │
      └────────────── ORB ──────────────────────────┘
```

### Компоненты CORBA

1. **IDL (Interface Definition Language)** - определяет интерфейсы объектов
2. **ORB (Object Request Broker)** - посредник для вызова удаленных методов
3. **Stub** - клиентская заглушка, генерируется из IDL
4. **Skeleton** - серверная заглушка, генерируется из IDL
5. **POA (Portable Object Adapter)** - адаптер для активации объектов на сервере
6. **IOR (Interoperable Object Reference)** - уникальная ссылка на удаленный объект

## IDL Определение

Интерфейсы определены в файле `idl/Library.idl`:

```idl
module Library {
    enum Genre { ... };
    struct Author { ... };
    struct Book { ... };
    struct Reader { ... };
    struct BorrowRecord { ... };
    
    interface LibraryService {
        void addBook(in Book book);
        void registerReader(in Reader reader);
        // ... другие методы
    };
};
```

## Реализация на Java

### Генерация кода из IDL

Используется компилятор `idlj` для генерации Java классов:

```bash
idlj -fall -td generated-sources/idl idl/Library.idl
```

Генерируются:
- `LibraryService.java` - интерфейс
- `LibraryServicePOA.java` - базовый класс для сервера
- `LibraryServiceHelper.java` - вспомогательные методы
- Структуры: `Book`, `Author`, `Reader`, `BorrowRecord`
- Enum: `Genre`

### Сервер (Java)

**Инициализация ORB:**
```java
Properties props = new Properties();
props.put("org.omg.CORBA.ORBInitialPort", "1050");
props.put("org.omg.CORBA.ORBInitialHost", "localhost");
ORB orb = ORB.init(args, props);
```

**Создание POA:**
```java
org.omg.CORBA.Object obj = orb.resolve_initial_references("RootPOA");
POA rootpoa = POAHelper.narrow(obj);
rootpoa.the_POAManager().activate();
```

**Активация объекта:**
```java
LibraryServiceImpl libraryService = new LibraryServiceImpl();
org.omg.CORBA.Object ref = rootpoa.servant_to_reference(libraryService);
LibraryService href = LibraryServiceHelper.narrow(ref);
```

**Генерация IOR:**
```java
String ior = orb.object_to_string(href);
// Сохранение в файл LibraryService.ior
```

**Реализация сервиса:**
```java
public class LibraryServiceImpl extends LibraryServicePOA {
    // Реализация методов интерфейса
    public void addBook(Book book) throws LibraryException { ... }
    // ...
}
```

### Клиент (Java)

**Инициализация ORB:**
```java
ORB orb = ORB.init(args, props);
```

**Чтение IOR:**
```java
String ior = readIOR("LibraryService.ior");
org.omg.CORBA.Object obj = orb.string_to_object(ior);
```

**Получение ссылки на объект:**
```java
LibraryService service = LibraryServiceHelper.narrow(obj);
```

**Вызов методов:**
```java
Book book = new Book();
book.title = "1984";
book.year = 1949;
// ...
service.addBook(book);
```

## Реализация на C++

### Генерация кода из IDL

Используется компилятор `omniidl` (omniORB):

```bash
omniidl -bcxx -Wba -Wbd=DynSK -Wbh=SK.hh -Wbs=SK.cc idl/Library.idl
```

Генерируются:
- `Library.hh` - заголовочный файл с интерфейсами
- `LibrarySK.cc` - скелетон для сервера
- `LibraryDynSK.cc` - динамический скелетон

### Сервер (C++)

**Инициализация ORB:**
```cpp
CORBA::ORB_var orb = CORBA::ORB_init(argc, argv);
```

**Создание POA:**
```cpp
CORBA::Object_var obj = orb->resolve_initial_references("RootPOA");
PortableServer::POA_var poa = PortableServer::POA::_narrow(obj);
PortableServer::POAManager_var pman = poa->the_POAManager();
pman->activate();
```

**Активация объекта:**
```cpp
LibraryServiceImpl* libraryService = new LibraryServiceImpl();
PortableServer::ObjectId_var oid = poa->activate_object(libraryService);
Library::LibraryService_var service = libraryService->_this();
```

**Реализация сервиса:**
```cpp
class LibraryServiceImpl : public POA_Library::LibraryService {
public:
    virtual void addBook(const Library::Book& book);
    // ...
};
```

### Клиент (C++)

**Инициализация и подключение:**
```cpp
CORBA::ORB_var orb = CORBA::ORB_init(argc, argv);
std::string ior = readIOR("LibraryService.ior");
CORBA::Object_var obj = orb->string_to_object(ior.c_str());
Library::LibraryService_var service = Library::LibraryService::_narrow(obj);
```

**Вызов методов:**
```cpp
Library::Book book;
book.title = CORBA::string_dup("1984");
book.year = 1949;
// ...
service->addBook(book);
```

## Протокол IIOP/GIOP

CORBA использует протокол **IIOP (Internet Inter-ORB Protocol)** поверх TCP/IP:

- **Порт по умолчанию**: 1050 (для ORB)
- **Формат**: бинарный протокол GIOP (General Inter-ORB Protocol)
- **Маршрутизация**: через ORB

## IOR (Interoperable Object Reference)

IOR - это строка, которая уникально идентифицирует удаленный объект:

```
IOR:000000000000002149444c3a4c6962726172792f4c696272617279536572766963653a312e3000000000000000010000000000000050000101000000000a3132372e302e302e31000000c80000000000000001000000000000000100000000000000010000000000000000
```

IOR содержит:
- Тип объекта (IDL интерфейс)
- Адрес сервера (IP и порт)
- Ключ объекта

## Преимущества CORBA

1. **Языковая независимость**: Java клиент может работать с C++ сервером и наоборот
2. **Платформенная независимость**: работает на разных ОС
3. **Типобезопасность**: строгая типизация через IDL
4. **Распределенность**: объекты могут находиться на разных машинах
5. **Стандартизация**: открытый стандарт OMG

## Сравнение с TCP/IP сокетами

| Характеристика | TCP/IP Сокеты | CORBA |
|----------------|--------------|-------|
| Протокол | Текстовый | Бинарный (IIOP) |
| Типизация | Слабая | Строгая (IDL) |
| Языковая независимость | Нет | Да |
| Сложность | Низкая | Средняя |
| Производительность | Средняя | Высокая |
| Отладка | Легкая | Средняя |
| Стандартизация | Нет | Да (OMG) |

## Запуск системы

### 1. Запуск ORB (если требуется)

Для некоторых конфигураций может потребоваться запуск Naming Service:

```bash
# Java
tnameserv -ORBInitialPort 1050

# C++ (omniORB)
omniNames -start 1050
```

### 2. Запуск сервера

**Java:**
```bash
cd java-server
mvn clean compile exec:java -Dexec.mainClass="com.library.LibraryServer"
```

**C++:**
```bash
cd cpp-server/build
cmake ..
make
./library_server
```

### 3. Запуск клиента

**Java:**
```bash
cd java-client
mvn clean compile exec:java -Dexec.mainClass="com.library.LibraryClient"
```

**C++:**
```bash
cd cpp-client/build
cmake ..
make
./library_client
```

## Кросс-платформенное взаимодействие

Благодаря CORBA, возможны следующие комбинации:

- ✅ Java клиент ↔ Java сервер
- ✅ C++ клиент ↔ C++ сервер
- ✅ **Java клиент ↔ C++ сервер**
- ✅ **C++ клиент ↔ Java сервер**

Все комбинации работают благодаря стандартному протоколу IIOP.

## Обработка исключений

CORBA поддерживает исключения через IDL:

```idl
exception LibraryException {
    string message;
};

interface LibraryService {
    void addBook(in Book book) raises (LibraryException);
};
```

**На клиенте:**
```java
try {
    service.addBook(book);
} catch (LibraryException e) {
    System.err.println("Error: " + e.message);
}
```

## Требования

### Java
- JDK с поддержкой CORBA (до Java 11) или альтернативная реализация
- Компилятор `idlj` (входит в JDK до версии 11)

### C++
- omniORB4 библиотека
- Компилятор `omniidl`
- CMake 3.10+

## Заключение

CORBA обеспечивает надежную, типобезопасную и распределенную архитектуру для связи между клиентом и сервером. Благодаря стандартизации OMG, клиенты и серверы на разных языках могут легко взаимодействовать друг с другом.

