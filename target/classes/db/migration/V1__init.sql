-- Flyway baseline schema for Bank Management System
CREATE TABLE roles (
  name VARCHAR(50) PRIMARY KEY
);

CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  email VARCHAR(200) NOT NULL UNIQUE,
  password VARCHAR(200) NOT NULL,
  full_name VARCHAR(200),
  date_of_birth DATE,
  gender VARCHAR(30),
  mobile_number VARCHAR(20) UNIQUE,
  aadhaar_number VARCHAR(12) UNIQUE,
  pan_number VARCHAR(10) UNIQUE,
  address TEXT,
  city VARCHAR(100),
  state VARCHAR(100),
  pin_code VARCHAR(10),
  country VARCHAR(100),
  security_question VARCHAR(255),
  security_answer_hash VARCHAR(200),
  kyc_status VARCHAR(40) DEFAULT 'VERIFIED',
  account_status VARCHAR(40) DEFAULT 'ACTIVE',
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP
);

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_name VARCHAR(50) NOT NULL REFERENCES roles(name) ON DELETE CASCADE,
  PRIMARY KEY(user_id, role_name)
);

CREATE TABLE accounts (
  id BIGSERIAL PRIMARY KEY,
  account_number VARCHAR(100) NOT NULL UNIQUE,
  account_holder VARCHAR(200) NOT NULL,
  pin VARCHAR(200) NOT NULL,
  account_type VARCHAR(50) NOT NULL,
  balance NUMERIC(19,4) DEFAULT 0,
  active BOOLEAN DEFAULT TRUE,
  owner_id BIGINT REFERENCES users(id)
);

CREATE TABLE transactions (
  id BIGSERIAL PRIMARY KEY,
  type VARCHAR(50),
  amount NUMERIC(19,4),
  balance_after NUMERIC(19,4),
  description TEXT,
  created_at TIMESTAMP DEFAULT now(),
  account_id BIGINT REFERENCES accounts(id)
);

CREATE TABLE branches (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(200),
  location VARCHAR(255)
);

CREATE TABLE loan_applications (
  id BIGSERIAL PRIMARY KEY,
  applicant_id BIGINT REFERENCES users(id),
  amount NUMERIC(19,4),
  tenure_months INT,
  status VARCHAR(50),
  remarks TEXT,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP
);

CREATE TABLE notifications (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT REFERENCES users(id),
  subject VARCHAR(255),
  message TEXT,
  read_flag BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT now()
);

CREATE TABLE beneficiaries (
  id BIGSERIAL PRIMARY KEY,
  owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  beneficiary_account_id BIGINT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
  nickname VARCHAR(120),
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP,
  CONSTRAINT uq_owner_beneficiary UNIQUE(owner_id, beneficiary_account_id)
);

CREATE TABLE audit_logs (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
  action VARCHAR(120),
  status VARCHAR(40),
  details TEXT,
  created_at TIMESTAMP DEFAULT now()
);

CREATE INDEX idx_accounts_owner ON accounts(owner_id);
CREATE INDEX idx_transactions_account ON transactions(account_id);
CREATE INDEX idx_beneficiaries_owner ON beneficiaries(owner_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);

INSERT INTO roles(name) VALUES('ADMIN'),('MANAGER'),('CUSTOMER') ON CONFLICT DO NOTHING;
