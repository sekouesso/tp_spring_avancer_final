-- V2__Insert_initial_data.sql
INSERT INTO roles (name, label, system_role) VALUES
                                                 ('CLIENT', 'Client', true),
                                                 ('AGENT', 'Agent Bancaire', true),
                                                 ('ADMIN', 'Administrateur', true);

INSERT INTO system_settings (setting_key, setting_value, value_type, description, editable) VALUES
                                                                                                ('DAILY_TRANSFER_LIMIT', '5000000', 'DECIMAL', 'Plafond journalier de virement', true),
                                                                                                ('TRANSFER_FEE_PERCENT', '0.5', 'DECIMAL', 'Frais de virement en %', true),
                                                                                                ('FEATURE_EXTERNAL_TRANSFER_ENABLED', 'true', 'BOOLEAN', 'Activation des virements externes', true),
                                                                                                ('TRANSFER_OTP_THRESHOLD', '500000', 'DECIMAL', 'Seuil pour exiger un OTP', true);