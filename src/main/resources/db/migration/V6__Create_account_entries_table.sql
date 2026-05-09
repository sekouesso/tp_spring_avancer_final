CREATE TABLE account_entries (
                                 id BIGSERIAL PRIMARY KEY,
                                 account_id BIGINT NOT NULL,
                                 transaction_id BIGINT,
                                 amount NUMERIC(19,4) NOT NULL,
                                 balance_after NUMERIC(19,4) NOT NULL,
                                 entry_type VARCHAR(20) NOT NULL,
                                 description TEXT,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 deleted_at TIMESTAMP,
                                 CONSTRAINT fk_account_entry_account FOREIGN KEY (account_id) REFERENCES bank_accounts(id),
                                 CONSTRAINT fk_account_entry_transaction FOREIGN KEY (transaction_id) REFERENCES bank_transactions(id)
);