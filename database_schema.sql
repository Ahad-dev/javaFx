-- Database Schema for User Registration and Authentication System (PostgreSQL)

-- Create database (run this separately from psql command line)
-- CREATE DATABASE user_auth_system;
-- \c user_auth_system;

-- Users table for storing user registration and login information
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE
);

-- Create index on email for faster lookups
CREATE INDEX idx_users_email ON users(email);

-- Create trigger function for updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to users table
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Work phone table for storing phone information
CREATE TABLE work_phones (
    phone_id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL,
    area_code VARCHAR(10),
    phone_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Create index on user_id for faster lookups
CREATE INDEX idx_work_phones_user_id ON work_phones(user_id);

-- Company information table
CREATE TABLE companies (
    company_id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL,
    company_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Create index on user_id for faster lookups
CREATE INDEX idx_companies_user_id ON companies(user_id);

-- Apply trigger to companies table
CREATE TRIGGER update_companies_updated_at BEFORE UPDATE ON companies
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Company address table
CREATE TABLE company_addresses (
    address_id SERIAL PRIMARY KEY,
    company_id INTEGER NOT NULL,
    street_address VARCHAR(255) NOT NULL,
    street_address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state_province VARCHAR(100) NOT NULL,
    postal_zip_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(company_id) ON DELETE CASCADE
);

-- Create index on company_id for faster lookups
CREATE INDEX idx_company_addresses_company_id ON company_addresses(company_id);

-- Apply trigger to company_addresses table
CREATE TRIGGER update_company_addresses_updated_at BEFORE UPDATE ON company_addresses
FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Sample queries for testing

-- Insert a new user with all information (PostgreSQL version)
-- Using RETURNING clause to get the generated ID
-- Step 1: Insert user basic info and return the user_id
INSERT INTO users (first_name, last_name, email, password) 
VALUES ('John', 'Doe', 'john.doe@example.com', 'hashed_password_here')
RETURNING user_id;

-- For a complete transaction, you would do:
DO $$
DECLARE
    new_user_id INTEGER;
    new_company_id INTEGER;
BEGIN
    -- Insert user
    INSERT INTO users (first_name, last_name, email, password) 
    VALUES ('John', 'Doe', 'john.doe@example.com', 'hashed_password_here')
    RETURNING user_id INTO new_user_id;
    
    -- Insert work phone
    INSERT INTO work_phones (user_id, area_code, phone_number) 
    VALUES (new_user_id, '555', '1234567');
    
    -- Insert company
    INSERT INTO companies (user_id, company_name) 
    VALUES (new_user_id, 'Tech Corp')
    RETURNING company_id INTO new_company_id;
    
    -- Insert company address
    INSERT INTO company_addresses (company_id, street_address, street_address_line2, city, state_province, postal_zip_code, country) 
    VALUES (new_company_id, '123 Main St', 'Suite 100', 'New York', 'NY', '10001', 'United States');
END $$;

-- Query to get complete user information with all related data
SELECT 
    u.user_id,
    u.first_name,
    u.last_name,
    u.email,
    u.created_at,
    u.last_login,
    wp.area_code,
    wp.phone_number,
    c.company_name,
    ca.street_address,
    ca.street_address_line2,
    ca.city,
    ca.state_province,
    ca.postal_zip_code,
    ca.country
FROM users u
LEFT JOIN work_phones wp ON u.user_id = wp.user_id
LEFT JOIN companies c ON u.user_id = c.user_id
LEFT JOIN company_addresses ca ON c.company_id = ca.company_id
WHERE u.email = 'john.doe@example.com';

-- Query for user login (verify email exists)
SELECT user_id, email, password, first_name, last_name 
FROM users 
WHERE email = 'john.doe@example.com' AND is_active = TRUE;

-- Update last login time
UPDATE users 
SET last_login = CURRENT_TIMESTAMP 
WHERE user_id = 1;

-- Query to check if email already exists (for registration validation)
SELECT COUNT(*) as email_count 
FROM users 
WHERE email = 'john.doe@example.com';

-- Delete user (cascade will automatically delete related records)
DELETE FROM users WHERE user_id = 1;

-- Get all active users
SELECT user_id, first_name, last_name, email, created_at, last_login 
FROM users 
WHERE is_active = TRUE 
ORDER BY created_at DESC;
