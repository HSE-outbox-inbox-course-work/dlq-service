CREATE TABLE IF NOT EXISTS transfer_payload (
    id BIGSERIAL NOT NULL,
    amount       INTEGER,
    to_account   VARCHAR(255),
    transfer_id  VARCHAR(255),
    from_account VARCHAR(255),

    CONSTRAINT pk_payload PRIMARY KEY (id)
);

COMMENT ON TABLE transfer_payload IS
'Таблица с обработанными данными payload сообщения о переводе';

COMMENT ON COLUMN transfer_payload.id IS
'Уникальный идентификатор payload записи';

COMMENT ON COLUMN transfer_payload.amount IS
'Сумма перевода';

COMMENT ON COLUMN transfer_payload.to_account IS
'Счет получателя';

COMMENT ON COLUMN transfer_payload.transfer_id IS
'Идентификатор перевода';

COMMENT ON COLUMN transfer_payload.from_account IS
'Счет отправителя';