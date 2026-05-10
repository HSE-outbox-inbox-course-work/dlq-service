# DLQ Service

Сервис для обработки и хранения недоставленных сообщений (Dead Letter Queue) в распределённых системах.

## Возможности

* получение dead messages из Apache Kafka;
* сохранение сообщений в PostgreSQL;
* REST API для просмотра сообщений;
* фильтрация сообщений по статусу и source topic.

## Назначение

Проект разработан в рамках курсовой работы по теме гарантированной доставки сообщений и обработки ошибок в распределённых системах.

## API

* `GET /dlq`
* `GET /dlq/{id}`
* `GET /dlq/status/{status}`
* `GET /dlq/sourcetopic/{sourceTopic}`

## Стек

* Java 21
* Spring Boot
* Spring Data JPA
* PostgreSQL
