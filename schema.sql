CREATE DATABASE IF NOT EXISTS task_manager_db;
USE task_manager_db;
CREATE TABLE IF NOT EXISTS tasks(
task_id INT AUTO_INCREMENT PRIMARY KEY,
title VARCHAR(100) NOT NULL,
description TEXT,
due_date DATE,
priority ENUM ('HIGH','MEDIUM','LOW') DEFAULT 'MEDIUM',
status ENUM ('PENDING','OVERDUE','COMPLETED') DEFAULT 'PENDING',
created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO tasks (title , description , due_date , priority , status) VALUES
('Finish Java DAO implementation', 'Write TaskDAOImpl class with CRUD methods', '2026-11-20', 'HIGH', 'PENDING'),
('Buy groceries', 'Need to get vegetables and milk', '2026-11-17', 'MEDIUM', 'PENDING'),
('Update Resume', 'Add Internship details', '2026-11-15', 'HIGH', 'OVERDUE'),
('Pay College Fees', 'Pay ₹2,275 for blazer and records', '2026-11-02', 'HIGH', 'COMPLETED'),
('Restock Skincare', 'Order Plum face wash and Dot & Key sunscreen', '2026-11-19', 'LOW', 'PENDING'),
('Prepare for SDE Interview', 'Practice Array and LinkedList DSA problems', '2026-11-25', 'HIGH', 'PENDING'),
('Fix Azure Deployment', 'Check resource group access configs', '2026-10-30', 'MEDIUM', 'COMPLETED'),
('Submit KGCAS Project Report', 'Write the 13-point PDF report with class diagrams', '2026-11-22', 'HIGH', 'PENDING'),
('Plan weekend trip', 'Look up train tickets to Ooty', '2026-11-28', 'LOW', 'PENDING'),
('Debug FilmFind App', 'Fix the dynamic movie fetch API issue', '2026-11-10', 'MEDIUM', 'COMPLETED');