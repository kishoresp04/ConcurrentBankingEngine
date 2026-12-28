CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;
CREATE TABLE IF NOT EXISTS accounts (
 account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 account_holder VARCHAR(100) NOT NULL,
 balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
 status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_balance_nonnegative CHECK (balance >= 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS transactions (
 transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 sender_account_id BIGINT NOT NULL,
 receiver_account_id BIGINT NOT NULL,
 amount DECIMAL(19,2) NOT NULL,
 status VARCHAR(20) NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_tx_amount CHECK (amount > 0),
 CONSTRAINT fk_tx_sender FOREIGN KEY (sender_account_id) REFERENCES accounts(account_id),
 CONSTRAINT fk_tx_receiver FOREIGN KEY (receiver_account_id) REFERENCES accounts(account_id),
 INDEX idx_tx_sender_time (sender_account_id, status, created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS ledger_entries (
 entry_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 transaction_id BIGINT NOT NULL,
 account_id BIGINT NOT NULL,
 entry_type VARCHAR(10) NOT NULL,
 amount DECIMAL(19,2) NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_entry_type CHECK (entry_type IN ('DEBIT','CREDIT')),
 CONSTRAINT chk_ledger_amount CHECK (amount > 0),
 CONSTRAINT fk_ledger_tx FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id),
 CONSTRAINT fk_ledger_account FOREIGN KEY (account_id) REFERENCES accounts(account_id),
 INDEX idx_ledger_tx (transaction_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS fraud_alerts (
 alert_id BIGINT AUTO_INCREMENT PRIMARY KEY,
 account_id BIGINT NOT NULL,
 transaction_id BIGINT NOT NULL,
 reason VARCHAR(255) NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
 CONSTRAINT fk_alert_account FOREIGN KEY (account_id) REFERENCES accounts(account_id),
 CONSTRAINT fk_alert_tx FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id)
) ENGINE=InnoDB;
