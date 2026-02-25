CREATE TABLE transactions
(
    id            SERIAL PRIMARY KEY,
    user_id       INTEGER        NOT NULL,
    type          VARCHAR(20)    NOT NULL,
    currency_code VARCHAR(10)    NOT NULL,
    amount        DECIMAL(18, 8) NOT NULL,
    price_at_time DECIMAL(18, 8),
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_transaction FOREIGN KEY (user_id) REFERENCES users (id)
);