-- V4__Create_document_and_notification_tables.sql

CREATE TABLE generated_documents (
                                     id BIGSERIAL PRIMARY KEY,
                                     document_number VARCHAR(50) UNIQUE NOT NULL,
                                     document_type VARCHAR(50) NOT NULL,
                                     file_name VARCHAR(255) NOT NULL,
                                     storage_path VARCHAR(500) NOT NULL,
                                     mime_type VARCHAR(100) NOT NULL,
                                     generated_at TIMESTAMP NOT NULL,
                                     generated_by_id BIGINT,
                                     owner_id BIGINT NOT NULL,
                                     account_id BIGINT,
                                     transaction_id BIGINT,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     CONSTRAINT fk_document_owner FOREIGN KEY (owner_id) REFERENCES users(id),
                                     CONSTRAINT fk_document_account FOREIGN KEY (account_id) REFERENCES bank_accounts(id),
                                     CONSTRAINT fk_document_transaction FOREIGN KEY (transaction_id) REFERENCES bank_transactions(id)
);

CREATE TABLE notifications (
                               id BIGSERIAL PRIMARY KEY,
                               channel VARCHAR(30) NOT NULL,
                               subject VARCHAR(255),
                               message TEXT NOT NULL,
                               status VARCHAR(30) NOT NULL,
                               sent_at TIMESTAMP,
                               failure_reason TEXT,
                               recipient_id BIGINT NOT NULL,
                               transaction_id BIGINT,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES users(id),
                               CONSTRAINT fk_notification_transaction FOREIGN KEY (transaction_id) REFERENCES bank_transactions(id)
);