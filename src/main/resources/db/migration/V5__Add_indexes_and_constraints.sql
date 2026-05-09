-- V5__Add_indexes_and_constraints.sql

-- Indexes pour performances
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_bank_accounts_customer ON bank_accounts(customer_id);
CREATE INDEX idx_bank_transactions_source ON bank_transactions(source_account_id);
CREATE INDEX idx_bank_transactions_reference ON bank_transactions(reference);
CREATE INDEX idx_audit_logs_actor ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_event_date ON audit_logs(event_date);
CREATE INDEX idx_notifications_recipient ON notifications(recipient_id);

-- Contraintes supplémentaires
ALTER TABLE bank_accounts ADD CONSTRAINT chk_balance_positive CHECK (balance >= 0);
ALTER TABLE bank_transactions ADD CONSTRAINT chk_amount_positive CHECK (amount > 0);