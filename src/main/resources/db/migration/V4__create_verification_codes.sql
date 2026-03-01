CREATE TABLE auth_codes
(
    id         SERIAL PRIMARY KEY,
    user_id    INTEGER    NOT NULL,
    code       VARCHAR(6) NOT NULL,
    expires_at TIMESTAMP  NOT NULL,
    used       BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_user_code FOREIGN KEY (user_id) REFERENCES users (id)
);