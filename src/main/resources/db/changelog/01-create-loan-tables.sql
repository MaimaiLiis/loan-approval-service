--liquibase formatted sql

--changeset MLP:1-create-loan-tables
CREATE TABLE loan_request (
    id UUID PRIMARY KEY,
    first_name VARCHAR(32) NOT NULL,
    last_name VARCHAR(32) NOT NULL,
    personal_code VARCHAR(11) NOT NULL,
    loan_amount DECIMAL(12, 2) NOT NULL,
    loan_period_months INT NOT NULL,
    interest_margin DECIMAL(5, 3) NOT NULL,
    euribor_rate DECIMAL(5, 3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    rejection_reason VARCHAR(255)
);

CREATE TABLE loan_schedule_item (
    id UUID PRIMARY KEY,
    loan_request_id UUID REFERENCES loan_request(id),
    payment_number INT NOT NULL,
    payment_date DATE NOT NULL,
    payment_amount DECIMAL(12, 2) NOT NULL,
    principal_amount DECIMAL(12, 2) NOT NULL,
    interest_amount DECIMAL(12, 2) NOT NULL,
    remaining_balance DECIMAL(12, 2) NOT NULL
);