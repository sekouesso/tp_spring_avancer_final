-- V3__Create_security_and_audit_tables.sql

CREATE TABLE refresh_tokens (
                                id BIGSERIAL PRIMARY KEY,
                                token VARCHAR(255) UNIQUE NOT NULL,
                                expires_at TIMESTAMP NOT NULL,
                                revoked BOOLEAN DEFAULT FALSE,
                                revoked_at TIMESTAMP,
                                device_info VARCHAR(255),
                                ip_address VARCHAR(45),
                                user_id BIGINT NOT NULL,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE otp_challenges (
                                id BIGSERIAL PRIMARY KEY,
                                channel VARCHAR(20) NOT NULL,
                                code_hash VARCHAR(255) NOT NULL,
                                purpose VARCHAR(50) NOT NULL,
                                status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
                                expires_at TIMESTAMP NOT NULL,
                                consumed_at TIMESTAMP,
                                attempt_count INT DEFAULT 0,
                                max_attempts INT DEFAULT 3,
                                user_id BIGINT NOT NULL,
                                related_transaction_id BIGINT,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                CONSTRAINT fk_otp_user FOREIGN KEY (user_id) REFERENCES users(id)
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
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users(id)
);