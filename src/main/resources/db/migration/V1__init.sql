-- Flyway baseline schema for Bank Management System
CREATE TABLE roles (
  name VARCHAR(50) PRIMARY KEY
);

CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  email VARCHAR(200) NOT NULL UNIQUE,
  password VARCHAR(200) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP
);

CREATE TABLE user_roles (
  user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_name VARCHAR(50) NOT NULL REFERENCES roles(name) ON DELETE CASCADE,
  PRIMARY KEY(user_id, role_name)
);

CREATE TABLE accounts (
  id SERIAL PRIMARY KEY,
  account_number VARCHAR(100) NOT NULL UNIQUE,
  account_type VARCHAR(50) NOT NULL,
  balance NUMERIC(19,4) DEFAULT 0,
  active BOOLEAN DEFAULT TRUE,
  owner_id INT REFERENCES users(id)
);

CREATE TABLE transactions (
  id SERIAL PRIMARY KEY,
  type VARCHAR(50),
  amount NUMERIC(19,4),
  balance_after NUMERIC(19,4),
  description TEXT,
  created_at TIMESTAMP DEFAULT now(),
  account_id INT REFERENCES accounts(id)
);

INSERT INTO roles(name) VALUES('ADMIN'),('MANAGER'),('CUSTOMER') ON CONFLICT DO NOTHING;
