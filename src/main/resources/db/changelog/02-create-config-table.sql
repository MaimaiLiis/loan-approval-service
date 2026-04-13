--liquibase formatted sql
--changeset MLP:2-create-config-table
CREATE TABLE system_configuration (
    config_key VARCHAR(50) PRIMARY KEY,
    config_value VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_configuration (config_key, config_value) VALUES ('EURIBOR_6M', '3.9');
INSERT INTO system_configuration (config_key, config_value) VALUES ('LOAN_INTEREST_MARGIN', '2.5');
INSERT INTO system_configuration (config_key, config_value) VALUES ('MAX_AGE_LIMIT', '75');
INSERT INTO system_configuration (config_key, config_value) VALUES ('MAX_LOAN_AMOUNT', '9999999999999999');