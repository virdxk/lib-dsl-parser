# Настройка CORBA для проекта

## Проблема с Java 11+

Начиная с Java 11, CORBA был удален из JDK. Это означает, что компилятор `idlj` больше не доступен в стандартной установке Java.

## Решения

### Для Java: Использовать JDK 8-10 (Рекомендуется)

Самый простой способ - использовать JDK 8-10, где CORBA еще доступен:

#### Быстрая установка (macOS)

Используйте скрипт для автоматической установки:

```bash
./install-jdk8.sh
```

**Важно для Apple Silicon (M1/M2/M3):**
- JDK 8 доступен только для Intel архитектуры
- Требуется Rosetta 2 (обычно уже установлен)
- Скрипт автоматически проверит наличие Rosetta 2

Скрипт автоматически:
- Проверит архитектуру и наличие Rosetta 2 (для Apple Silicon)
- Установит Temurin JDK 8 через Homebrew
- Найдет путь к JDK 8
- Проверит наличие `idlj`
- Покажет инструкции по настройке

#### Ручная установка

1. **Установка JDK 8-10:**

   **macOS (через Homebrew):**
   ```bash
   brew install --cask temurin@8
   # или
   brew install --cask temurin@11
   ```

   **Ubuntu/Debian:**
   ```bash
   sudo apt-get install openjdk-8-jdk
   # или
   sudo apt-get install openjdk-11-jdk
   ```

2. **Установка JAVA_HOME:**
   ```bash
   # Автоматически найти JDK 8
   export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
   
   # Или вручную для JDK 8
   export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-8.jdk/Contents/Home
   
   # Или для Java 11
   export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-11.jdk/Contents/Home
   
   # Добавить в PATH
   export PATH=$JAVA_HOME/bin:$PATH
   ```

3. **Проверка установки:**
   ```bash
   java -version
   which idlj
   idlj -version
   ```

4. **Сделать настройку постоянной:**
   
   Добавьте в `~/.zshrc` или `~/.bash_profile`:
   ```bash
   export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
   export PATH=$JAVA_HOME/bin:$PATH
   ```
   
   Затем выполните:
   ```bash
   source ~/.zshrc
   # или
   source ~/.bash_profile
   ```

### Вариант 2: Использовать GlassFish CORBA

Можно использовать альтернативную реализацию CORBA от GlassFish:

1. **Скачать GlassFish:**
   ```bash
   # Скачайте GlassFish с официального сайта
   # https://glassfish.org/download/
   ```

2. **Использовать idlj из GlassFish:**
   ```bash
   export PATH=$PATH:/path/to/glassfish/bin
   ```

### Вариант 3: Предварительная генерация IDL файлов

Если у вас есть доступ к JDK 8-10 на другой машине, можно сгенерировать IDL файлы заранее:

1. **На машине с JDK 8-10:**
   ```bash
   cd java-server
   idlj -fall -td target/generated-sources/idl ../idl/Library.idl
   ```

2. **Скопировать сгенерированные файлы:**
   ```bash
   # Скопируйте папку target/generated-sources/idl в проект
   ```

3. **Исключить генерацию IDL из pom.xml:**
   ```xml
   <skip>true</skip>
   ```

## Проверка установки (Java)

После установки JDK 8-10, проверьте:

```bash
java -version
# Должно показать Java 8, 9, 10 или 11

which idlj
# Должно показать путь к idlj

idlj -version
# Должно показать версию idlj
```

---

### Для C++: Установка omniORB

Для компиляции и запуска C++ сервера и клиента требуется omniORB - реализация CORBA для C++.

#### Быстрая установка (macOS)

```bash
# Установка pkg-config (если еще не установлен)
brew install pkg-config

# Установка omniORB
brew install omniorb
```

#### Установка на других системах

**Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install pkg-config libomniorb4-dev omniorb-idl
```

**Fedora/RHEL:**
```bash
sudo dnf install pkg-config omniorb-devel
```

#### Проверка установки (C++)

После установки omniORB, проверьте наличие необходимых инструментов:

```bash
# Проверка pkg-config
pkg-config --version

# Проверка omniORB
pkg-config --exists omniORB4 && echo "omniORB4 found" || echo "omniORB4 not found"

# Проверка omniidl
omniidl -v
```

Если все команды выполняются успешно, установка прошла успешно.

#### Решение проблем (C++)

**Проблема: `pkg-config` не найден**
- Установите pkg-config: `brew install pkg-config` (macOS) или `sudo apt-get install pkg-config` (Ubuntu)

**Проблема: `omniORB4` не найден**
- Установите omniORB: `brew install omniorb` (macOS) или `sudo apt-get install libomniorb4-dev` (Ubuntu)

**Проблема: `omniidl` не найден**
- Убедитесь, что omniORB установлен полностью
- Проверьте, что путь к `omniidl` добавлен в `PATH`: `which omniidl`

**Проблема: CMake не может найти omniORB**
- Убедитесь, что `pkg-config` установлен и доступен
- Проверьте, что omniORB установлен: `pkg-config --exists omniORB4`
- Перезапустите терминал после установки omniORB

---

## Запуск проекта

### Java сервер/клиент

После правильной настройки:

```bash
# Запуск сервера
./start.sh java-server

# Запуск клиента (в другом терминале)
./start.sh java-client
```

### C++ сервер/клиент

После правильной настройки:

```bash
# Запуск сервера
./start.sh cpp-server

# Запуск клиента (в другом терминале)
./start.sh cpp-client
```

## Альтернативные решения

Если CORBA недоступен, можно:

1. **Использовать gRPC** (более современная альтернатива)
2. **Использовать REST API** (HTTP/JSON)
3. **Использовать Apache Thrift** (кроссплатформенный RPC)

## Дополнительная информация

- [CORBA Specification](https://www.omg.org/spec/CORBA/)
- [Java CORBA Tutorial](https://docs.oracle.com/javase/8/docs/technotes/guides/idl/)
- [omniORB Documentation](https://omniorb.sourceforge.net/)
- [GlassFish Project](https://glassfish.org/)

