CREATE TABLE orders (
    id              UUID PRIMARY KEY,
    client_order_id VARCHAR(64)  NOT NULL UNIQUE,
    account_id      VARCHAR(64)  NOT NULL,
    symbol          VARCHAR(16)  NOT NULL,
    side            VARCHAR(4)   NOT NULL,
    order_type      VARCHAR(10)  NOT NULL,
    quantity        BIGINT       NOT NULL,
    limit_price     NUMERIC(19, 4),
    status          VARCHAR(20)  NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_orders_account_id ON orders (account_id);
