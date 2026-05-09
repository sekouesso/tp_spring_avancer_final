-- V1__Create_base_tables.sql
CREATE TABLE roles (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(50) UNIQUE NOT NULL,
                       label VARCHAR(100),
                       description TEXT,
                       system_role BOOLEAN DEFAULT FALSE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       customer_number VARCHAR(50) UNIQUE,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       phone_number VARCHAR(20) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       status VARCHAR(30) NOT NULL,
                       birth_date DATE,
                       kyc_reference VARCHAR(100),
                       last_login_at TIMESTAMP,
                       failed_login_count INT DEFAULT 0,
                       locked_until TIMESTAMP,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       deleted_at TIMESTAMP,
                       version BIGINT DEFAULT 0
);

CREATE TABLE bank_accounts (
                               id BIGSERIAL PRIMARY KEY,
                               account_number VARCHAR(50) UNIQUE NOT NULL,
                               iban VARCHAR(50) UNIQUE,
                               type VARCHAR(30) NOT NULL,
                               currency VARCHAR(3) NOT NULL DEFAULT 'XOF',
                               balance NUMERIC(19,4) NOT NULL DEFAULT 0,
                               available_balance NUMERIC(19,4) NOT NULL DEFAULT 0,
                               status VARCHAR(30) NOT NULL,
                               opened_at TIMESTAMP NOT NULL,
                               closed_at TIMESTAMP,
                               daily_transfer_limit NUMERIC(19,4),
                               customer_id BIGINT NOT NULL,
                               agency_id BIGINT,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               deleted_at TIMESTAMP,
                               version BIGINT DEFAULT 0,
                               CONSTRAINT fk_bankaccount_customer FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE bank_transactions (
                                   id BIGSERIAL PRIMARY KEY,
                                   reference VARCHAR(50) UNIQUE NOT NULL,
                                   type VARCHAR(30) NOT NULL,
                                   channel VARCHAR(30),
                                   amount NUMERIC(19,4) NOT NULL,
                                   fee_amount NUMERIC(19,4) DEFAULT 0,
                                   net_amount NUMERIC(19,4),
                                   currency VARCHAR(3) NOT NULL DEFAULT 'XOF',
                                   status VARCHAR(30) NOT NULL,
                                   reason TEXT,
                                   executed_at TIMESTAMP,
                                   rejected_at TIMESTAMP,
                                   rejection_reason TEXT,
                                   source_account_id BIGINT,
                                   target_account_id BIGINT,
                                   beneficiary_id BIGINT,
                                   initiated_by_id BIGINT NOT NULL,
                                   approved_by_id BIGINT,
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   deleted_at TIMESTAMP,
                                   version BIGINT DEFAULT 0
);

CREATE TABLE beneficiaries (
                               id BIGSERIAL PRIMARY KEY,
                               label VARCHAR(100) NOT NULL,
                               beneficiary_type VARCHAR(30) NOT NULL,
                               bank_name VARCHAR(100),
                               account_number VARCHAR(50) NOT NULL,
                               iban VARCHAR(50),
                               status VARCHAR(30) NOT NULL,
                               is_favorite BOOLEAN DEFAULT FALSE,
                               owner_id BIGINT NOT NULL,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               deleted_at TIMESTAMP,
                               version BIGINT DEFAULT 0
);

CREATE TABLE system_settings (
                                 id BIGSERIAL PRIMARY KEY,
                                 setting_key VARCHAR(100) UNIQUE NOT NULL,
                                 setting_value VARCHAR(500) NOT NULL,
                                 value_type VARCHAR(30) NOT NULL,
                                 description TEXT,
                                 category VARCHAR(50),
                                 editable BOOLEAN DEFAULT TRUE,
                                 updated_at_business TIMESTAMP,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_logs (
                            id BIGSERIAL PRIMARY KEY,
                            event_date TIMESTAMP NOT NULL,
                            action VARCHAR(100) NOT NULL,
                            result VARCHAR(30) NOT NULL,
                            module VARCHAR(50),
                            details TEXT,
                            ip_address VARCHAR(45),
                            user_agent VARCHAR(255),
                            correlation_id VARCHAR(100),
                            actor_id BIGINT,
                            target_id BIGINT,
                            target_type VARCHAR(50),
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE generated_documents (
                                     id BIGSERIAL PRIMARY KEY,
                                     document_number VARCHAR(50) UNIQUE NOT NULL,
                                     document_type VARCHAR(50) NOT NULL,
                                     file_name VARCHAR(255) NOT NULL,
                                     storage_path VARCHAR(500) NOT NULL,
                                     mime_type VARCHAR(100) NOT NULL,
                                     generated_at TIMESTAMP NOT NULL,
                                     generated_by_id BIGINT,
                                     owner_id BIGINT,
                                     account_id BIGINT,
                                     transaction_id BIGINT,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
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
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);