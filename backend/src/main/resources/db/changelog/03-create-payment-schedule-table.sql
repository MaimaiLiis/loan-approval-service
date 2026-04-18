--liquibase formatted sql
--changeset MLP:3-create-payment-table
CREATE TABLE loan_payment_schedule (
    id UUID PRIMARY KEY,
    loan_request_id UUID NOT NULL,
    payment_date DATE NOT NULL,
    payment_amount DECIMAL(19, 4) NOT NULL,
    principal_amount DECIMAL(19, 4) NOT NULL,
    interest_amount DECIMAL(19, 4) NOT NULL,
    remaining_balance DECIMAL(19, 4) NOT NULL,
    CONSTRAINT fk_loan_request FOREIGN KEY (loan_request_id) REFERENCES loan_request(id)
);
