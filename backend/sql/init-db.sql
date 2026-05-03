-- Create database
CREATE DATABASE sql_ai_db;

-- Connect to the database
\c sql_ai_db;

-- Create users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create orders table
CREATE TABLE orders (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better query performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_created_at ON users(created_at);
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_created_at ON orders(created_at);

-- Seed data for users
INSERT INTO users (name, email, created_at) VALUES
('Alice Johnson', 'alice@example.com', CURRENT_TIMESTAMP - INTERVAL '5 days'),
('Bob Smith', 'bob@example.com', CURRENT_TIMESTAMP - INTERVAL '4 days'),
('Charlie Brown', 'charlie@example.com', CURRENT_TIMESTAMP - INTERVAL '3 days'),
('Diana Prince', 'diana@example.com', CURRENT_TIMESTAMP - INTERVAL '2 days'),
('Eve Wilson', 'eve@example.com', CURRENT_TIMESTAMP - INTERVAL '1 day'),
('Frank Castle', 'frank@example.com', CURRENT_TIMESTAMP),
('Grace Hopper', 'grace@example.com', CURRENT_TIMESTAMP),
('Henry Ford', 'henry@example.com', CURRENT_TIMESTAMP),
('Iris West', 'iris@example.com', CURRENT_TIMESTAMP),
('Jack Ryan', 'jack@example.com', CURRENT_TIMESTAMP);

-- Seed data for orders
INSERT INTO orders (user_id, amount, created_at) VALUES
(1, 150.00, CURRENT_TIMESTAMP - INTERVAL '5 days'),
(1, 250.00, CURRENT_TIMESTAMP - INTERVAL '4 days'),
(2, 100.00, CURRENT_TIMESTAMP - INTERVAL '3 days'),
(2, 300.00, CURRENT_TIMESTAMP - INTERVAL '2 days'),
(3, 75.50, CURRENT_TIMESTAMP - INTERVAL '1 day'),
(3, 200.00, CURRENT_TIMESTAMP),
(4, 500.00, CURRENT_TIMESTAMP),
(5, 120.00, CURRENT_TIMESTAMP),
(6, 350.00, CURRENT_TIMESTAMP),
(7, 180.00, CURRENT_TIMESTAMP);

-- Verify data
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as order_count FROM orders;
