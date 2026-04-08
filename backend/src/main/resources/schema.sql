-- Smart CA, Tax & Compliance Automation Portal
-- MySQL Schema - For reference / manual setup
-- The application uses JPA ddl-auto=update, so these tables are auto-created.
-- Run this script manually only if you prefer manual schema setup.

CREATE DATABASE IF NOT EXISTS smartca_db;
USE smartca_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id CHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CA_STAFF', 'CLIENT') NOT NULL,
    phone VARCHAR(20),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- CA Profiles table
CREATE TABLE IF NOT EXISTS ca_profiles (
    ca_id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL UNIQUE,
    firm_name VARCHAR(255) NOT NULL,
    license_number VARCHAR(100) NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Clients table
CREATE TABLE IF NOT EXISTS clients (
    client_id CHAR(36) PRIMARY KEY,
    ca_id CHAR(36) NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    kyc_status ENUM('PENDING', 'VERIFIED', 'REJECTED') DEFAULT 'PENDING',
    FOREIGN KEY (ca_id) REFERENCES ca_profiles(ca_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Documents table
CREATE TABLE IF NOT EXISTS documents (
    document_id CHAR(36) PRIMARY KEY,
    client_id CHAR(36) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    upload_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    extracted_data TEXT,
    FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Compliance Tasks table
CREATE TABLE IF NOT EXISTS compliance_tasks (
    task_id CHAR(36) PRIMARY KEY,
    client_id CHAR(36) NOT NULL,
    task_name VARCHAR(255) NOT NULL,
    due_date DATE,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'OVERDUE') DEFAULT 'PENDING',
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
    notification_id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    message VARCHAR(500) NOT NULL,
    type ENUM('EMAIL', 'SMS', 'IN_APP') NOT NULL,
    status ENUM('SENT', 'PENDING', 'FAILED') DEFAULT 'PENDING',
    sent_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Filings table
CREATE TABLE IF NOT EXISTS filings (
    filing_id CHAR(36) PRIMARY KEY,
    client_id CHAR(36) NOT NULL,
    filing_type VARCHAR(255) NOT NULL,
    status ENUM('DRAFT', 'UNDER_REVIEW', 'SUBMITTED', 'ACKNOWLEDGED', 'COMPLETED') DEFAULT 'DRAFT',
    submission_date DATE,
    FOREIGN KEY (client_id) REFERENCES clients(client_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Subscriptions table
CREATE TABLE IF NOT EXISTS subscriptions (
    subscription_id CHAR(36) PRIMARY KEY,
    ca_id CHAR(36) NOT NULL,
    plan_type VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    payment_status ENUM('PENDING', 'COMPLETED', 'FAILED', 'REFUNDED') DEFAULT 'PENDING',
    FOREIGN KEY (ca_id) REFERENCES ca_profiles(ca_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Payments table
CREATE TABLE IF NOT EXISTS payments (
    payment_id CHAR(36) PRIMARY KEY,
    subscription_id CHAR(36) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_method VARCHAR(100),
    FOREIGN KEY (subscription_id) REFERENCES subscriptions(subscription_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Indexes for performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_clients_ca_id ON clients(ca_id);
CREATE INDEX idx_documents_client_id ON documents(client_id);
CREATE INDEX idx_compliance_tasks_client_id ON compliance_tasks(client_id);
CREATE INDEX idx_compliance_tasks_status ON compliance_tasks(status);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_filings_client_id ON filings(client_id);
CREATE INDEX idx_filings_status ON filings(status);
CREATE INDEX idx_subscriptions_ca_id ON subscriptions(ca_id);
CREATE INDEX idx_payments_subscription_id ON payments(subscription_id);
