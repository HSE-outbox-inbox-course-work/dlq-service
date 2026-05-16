CREATE TABLE IF NOT EXISTS dead_letter_queue (
    id          BIGSERIAL    NOT NULL,
    transfer_id VARCHAR(255) NOT NULL,
    raw_payload TEXT         NOT NULL,
    error       TEXT,
    error_type  VARCHAR(255) NOT NULL,
    topic       VARCHAR(255) NOT NULL,
    timestamp   BIGINT       NOT NULL,
    payload_id  BIGINT       UNIQUE,
    status      VARCHAR(20)  NOT NULL CHECK (status IN ('DEAD', 'REPROCESSING', 'RESTORED', 'RETRY_EXHAUSTED')),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    retry_count INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT  pk_dlq PRIMARY KEY (id),

    CONSTRAINT fk_dead_letter_payload FOREIGN KEY (payload_id) REFERENCES transfer_payload(id)
);

COMMENT ON TABLE dead_letter_queue IS
'Таблица сообщений, попавших в Dead Letter Queue';

COMMENT ON COLUMN dead_letter_queue.id IS
'Уникальный идентификатор записи DLQ';

COMMENT ON COLUMN dead_letter_queue.transfer_id IS
'Идентификатор перевода из Kafka сообщения';

COMMENT ON COLUMN dead_letter_queue.raw_payload IS
'Исходный необработанный payload сообщения в формате JSON';

COMMENT ON COLUMN dead_letter_queue.error IS
'Текст ошибки обработки сообщения';

COMMENT ON COLUMN dead_letter_queue.error_type IS
'Тип ошибки обработки сообщения';

COMMENT ON COLUMN dead_letter_queue.topic IS
'Kafka topic, из которого получено сообщение';

COMMENT ON COLUMN dead_letter_queue.timestamp IS
'Время получения сообщения из Kafka в формате Unix timestamp';

COMMENT ON COLUMN dead_letter_queue.payload_id IS
'Ссылка на обработанный payload перевода';

COMMENT ON COLUMN dead_letter_queue.status IS
'Текущий статус сообщения в процессе обработки';

COMMENT ON COLUMN dead_letter_queue.created_at IS
'Timestamp сохранения сообщения в DLQ';

COMMENT ON COLUMN dead_letter_queue.retry_count IS
'Количество попыток повторной обработки сообщения';