create database helpdeskdb;
use helpdeskdb;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    fullname VARCHAR(100),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),
    email VARCHAR(100),
    phone_number VARCHAR(20)
);


CREATE TABLE agents (
    agent_id INT PRIMARY KEY AUTO_INCREMENT,
    fullname VARCHAR(100),
    username VARCHAR(50) UNIQUE,
    password VARCHAR(255),
    email VARCHAR(100)
);


CREATE TABLE tickets (
    ticket_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255),
    description TEXT,
    ticket_number VARCHAR(50) UNIQUE,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by INT,
    assigned_to INT,
    contact_number VARCHAR(20),
    email_id VARCHAR(100),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (assigned_to) REFERENCES agents(agent_id)
);


INSERT INTO users (fullname, username, password, email, phone_number) 
VALUES 
('John Doe', 'johndoe', 'password123', 'johndoe@example.com', '1234567890'),
('Jane Smith', 'janesmith', 'password456', 'janesmith@example.com', '0987654321');


INSERT INTO agents (fullname, username, password, email) 
VALUES 
('Agent A', 'agenta', 'agentpass1', 'agenta@example.com'),
('Agent B', 'agentb', 'agentpass2', 'agentb@example.com');


INSERT INTO tickets (title, description, ticket_number, created_by, contact_number, email_id, assigned_to) 
VALUES 
('Issue with Login', 'Unable to login to the account', 'TKT-001', 1, '1234567890', 'johndoe@example.com', 1),
('Payment Failure', 'Payment not processed correctly', 'TKT-002', 2, '0987654321', 'janesmith@example.com', 2);
ALTER TABLE tickets
ADD COLUMN state ENUM('open', 'inprogress', 'pending', 'closed', 'cancelled', 'completed') DEFAULT 'open',
ADD COLUMN priority ENUM('high', 'medium', 'low') DEFAULT 'medium';
ALTER TABLE tickets
ADD COLUMN comments TEXT;  
