CREATE TABLE payments(
    id                  UUID PRIMARY KEY,
    order_id            VARCHAR(64) NOT NULL,
    customer_id         VARCHAR(64) NOT NULL,
    amount_cents        BIGINT NOT NULL CHECK(amount_cents > 0),
    currency            CHAR(3) NOT NULL DEFAULT 'USD',
    status              VARCHAR(20) NOT NULL,
    card_last4          CHAR(4),
    bank_authorization_id VARCHAR(64),
    bank_capture_id     VARCHAR(64),
    bank_void_id        VARCHAR(64),
    bank_refund_id      VARCHAR(64),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    authorized_at       TIMESTAMPTZ,
    captured_at         TIMESTAMPTZ,
    voided_at           TIMESTAMPTZ,
    refunded_at         TIMESTAMPTZ,
    
)