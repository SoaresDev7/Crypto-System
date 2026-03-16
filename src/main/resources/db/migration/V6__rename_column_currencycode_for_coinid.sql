ALTER TABLE wallets RENAME COLUMN currency_code TO coin_id;
ALTER TABLE transactions RENAME COLUMN currency_code TO coin_id;