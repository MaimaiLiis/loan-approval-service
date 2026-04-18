--liquibase formatted sql
--changeset MLP:2-create-config-table
CREATE TABLE system_configuration (
    config_key VARCHAR(50) PRIMARY KEY,
    config_value VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_configuration (config_key, config_value) VALUES ('EURIBOR_6M', '3.9');
INSERT INTO system_configuration (config_key, config_value) VALUES ('MAX_AGE_LIMIT', '70');
INSERT INTO system_configuration (config_key, config_value) VALUES ('MAX_LOAN_AMOUNT', '999999999');