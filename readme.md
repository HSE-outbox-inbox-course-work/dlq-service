# DLQ Service

Сервис для обработки и хранения недоставленных сообщений (Dead Letter Queue) в распределённых системах.

## Назначение проекта

Проект разработан в рамках курсовой работы по теме гарантированной доставки сообщений и обработки ошибок в распределённых системах.

Сервис принимает сообщения из Apache Kafka, сохраняет их в PostgreSQL и предоставляет REST API для анализа и повторной обработки сообщений.

---

# Архитектура

```text
Producer -> Kafka -> DLQ Service -> PostgreSQL
```

Если сообщение не может быть успешно обработано, оно попадает в Dead Letter Queue (DLQ) для последующего анализа или повторной отправки.

---

## Retry механизм и защита от бесконечных повторных обработок

Сервис поддерживает механизм повторной отправки сообщений из Dead Letter Queue обратно в Kafka.

Для предотвращения бесконечных циклов повторной обработки используется ограничение на количество retry-попыток.

После достижения порога сообщение получает статус `RETRY_EXHAUSTED` и больше не может быть повторно отправлено автоматически.

### Жизненный цикл сообщения

Сообщение может находиться в одном из состояний:

* `DEAD` - сообщение попало в DLQ после ошибки обработки;
* `REPROCESSING` - выполняется повторная отправка сообщения;
* `SENT_TO_KAFKA` - сообщение повторно отправлено в Kafka;
* `RETRY_EXHAUSTED` - превышен лимит повторных попыток обработки;
* `RESTORED` - Kafka приняла сообщение и оно было востановлено.

# Возможности

* получение dead messages из Apache Kafka;
* сохранение raw payload сообщений;
* хранение распарсенного payload в отдельной таблице;
* REST API для просмотра сообщений;
* фильтрация сообщений по типу ошибки и Kafka topic;
* centralized exception handling;
* миграции базы данных через Liquibase;
* retry/reprocessing сообщений;
* отслеживание статуса сообщений.

---

# Стек технологий

* Java 21
* Spring Boot
* Spring Kafka
* Spring Data JPA
* PostgreSQL
* Liquibase
* MapStruct
* Lombok

---

# Структура базы данных

## Таблица `dead_letter_queue`

Хранит:

* метаданные сообщения;
* raw payload;
* тип ошибки;
* статус обработки;
* количество retry;
* ссылку на распарсенный payload.

## Таблица `transfer_payload`

Хранит обработанные данные перевода:

* amount;
* from_account;
* to_account;
* transfer_id.

---

# Пример Kafka сообщения

```json
{
  "transfer_id": "tr-1001",
  "payload": "{\"amount\":500,\"to_account\":\"ACC-2\",\"transfer_id\":\"tr-1001\",\"from_account\":\"ACC-1\"}",
  "error": "Validation failed",
  "error_type": "BUSINESS",
  "topic": "accounts.money.transferred",
  "timestamp": 1778518636
}
```

---

# REST API

Получить все сообщения

```
GET /dlq
```

---

Получить сообщение по id

```
GET /dlq/{id}
```

---

Получить сообщения по типу ошибки

```
GET /dlq/errortype/{errorType}
```

---

Получить сообщения по topic

```
GET /dlq/topic/{topic}
```

---

Retry сообщения

```http
POST /dlq/{id}/retry
```

---

Получить все payloads

```
GET /payload
```

---

Получить payload по id

```
GET /payload/{id}
```

---

# Запуск проекта

## Требования

* Java 21
* Apache Kafka
* Maven

---

## Настройка application.yaml

Указать параметры подключения к PostgreSQL и Kafka.

---

## Запуск приложения

```bash
mvn spring-boot:run
```

---

# Миграции

Для управления схемой БД используется Liquibase.

Миграции находятся в:

```text
src/main/resources/db
```
