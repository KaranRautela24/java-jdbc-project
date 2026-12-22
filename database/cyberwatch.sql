
USE cyberwatch_db;

-- 1. Users table
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    account_status ENUM('ACTIVE', 'BLOCKED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Login logs table
CREATE TABLE login_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    entered_username VARCHAR(50) NOT NULL,
    login_status ENUM('SUCCESS', 'FAILED') NOT NULL,
    failure_reason VARCHAR(100),
    source_ip VARCHAR(45),
    attempt_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 3. Security incidents table
CREATE TABLE security_incidents (
    incident_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    incident_type VARCHAR(100) NOT NULL,
    description TEXT,
    source_ip VARCHAR(45),
    severity ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'LOW',
    status ENUM('OPEN', 'INVESTIGATING', 'RESOLVED') DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- 4. Blocked accounts table
CREATE TABLE blocked_accounts (
    block_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    is_manual BOOLEAN DEFAULT FALSE,

    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Useful indexes
CREATE INDEX idx_login_username ON login_logs(entered_username);
CREATE INDEX idx_login_ip ON login_logs(source_ip);
CREATE INDEX idx_login_time ON login_logs(attempt_time);
CREATE INDEX idx_incident_status ON security_incidents(status);
