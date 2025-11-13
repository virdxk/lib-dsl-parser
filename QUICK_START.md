# Быстрый старт с CORBA

## Проблема: `idlj not found`

Если вы видите ошибку `ERROR: idlj not found. CORBA requires JDK 8-10.`, это означает, что у вас установлена Java 11+, а CORBA был удален из JDK начиная с Java 11.

## Решение: Установка JDK 8

### Шаг 1: Установите JDK 8

**macOS (через Homebrew):**
```bash
./install-jdk8.sh
```

Или вручную:
```bash
brew install --cask temurin@8
```

### Шаг 2: Переключитесь на JDK 8

```bash
source switch-to-jdk8.sh
```

Или вручную:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH=$JAVA_HOME/bin:$PATH
```

### Шаг 3: Проверьте установку

```bash
java -version
# Должно показать Java 8

idlj -version
# Должно показать версию idlj
```

### Шаг 4: Запустите проект

```bash
./start.sh java-server
```

## Постоянная настройка

Чтобы сделать JDK 8 активным по умолчанию, добавьте в `~/.zshrc`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 1.8)
export PATH=$JAVA_HOME/bin:$PATH
```

Затем выполните:
```bash
source ~/.zshrc
```

## Альтернативные решения

Если установка JDK 8 невозможна, можно:

1. **Использовать предварительно сгенерированные IDL файлы** (см. [CORBA_SETUP.md](CORBA_SETUP.md))
2. **Использовать альтернативную реализацию CORBA** (GlassFish)
3. **Переключиться на другую технологию** (gRPC, REST API)

## Дополнительная информация

- Подробные инструкции: [CORBA_SETUP.md](CORBA_SETUP.md)
- Основной README: [README.md](README.md)

