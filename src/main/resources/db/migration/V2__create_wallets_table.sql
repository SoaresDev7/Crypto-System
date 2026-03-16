CREATE TABLE wallets
(
    id            SERIAL PRIMARY KEY,
    user_id       INTEGER     NOT NULL,
    currency_code VARCHAR(10) NOT NULL,
    balance       DECIMAL(18, 8) DEFAULT 0.0,
    updated_at    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    UNIQUE (user_id, currency_code)
);