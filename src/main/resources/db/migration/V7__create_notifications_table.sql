CREATE TABLE notifications
(
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER REFERENCES users (id),
    message    TEXT NOT NULL,
    is_read    BOOLEAN   DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);