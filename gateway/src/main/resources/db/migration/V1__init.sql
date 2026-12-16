CREATE TABLE payments(
    id                  UUID PRIMARY KEY,
    order_id            VARCHAR(64) NOT NULL,
    customer_id         VARCHAR(64) NOT NULL,
    amount_cents        BIGINT NOT NULL CHECK(amount_cents > 0),
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    status              VARCHAR(20) NOT NULL,
    card_last4          VARCHAR(4),
    bank_authorization_id VARCHAR(64),
    bank_capture_id     VARCHAR(64),
    bank_void_id        VARCHAR(64),
    bank_refund_id      VARCHAR(64),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    authorized_at       TIMESTAMPTZ,
    captured_at         TIMESTAMPTZ,
    voided_at           TIMESTAMPTZ,
    refunded_at         TIMESTAMPTZ,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payments_order ON payments (order_id);
CREATE INDEX idx_payments_customer ON payments (customer_id, created_at DESC);
CREATE INDEX idx_payments_status ON payments (status, updated_at);

CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(255) NOT NULL,
    operation       VARCHAR(20)  NOT NULL,
    request_hash    VARCHAR(64)     NOT NULL,
    state           VARCHAR(20)  NOT NULL,
    payment_id      UUID REFERENCES payments(id),
    response_status INT,
    response_body   TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (idempotency_key, operation)
);

CREATE TABLE payment_events (
    id          BIGSERIAL PRIMARY KEY,
    payment_id  UUID NOT NULL REFERENCES payments(id),
    from_status VARCHAR(20),
    to_status   VARCHAR(20) NOT NULL,
    detail      TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_events_payment ON payment_events(payment_id, created_at);

