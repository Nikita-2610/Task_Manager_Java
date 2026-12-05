CREATE DATABASE IF NOT EXISTS task_manager;
USE task_manager;

CREATE TABLE IF NOT EXISTS tasks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL,
    description TEXT,
    status ENUM('Pending','In Progress','Completed') NOT NULL DEFAULT 'Pending',
    priority ENUM('Low','Medium','High') NOT NULL DEFAULT 'Medium',
    due_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO tasks (title, description, status, priority, due_date) VALUES
('Complete Java assignment', 'Finish the Task Manager project', 'In Progress', 'High', DATE_ADD(CURDATE(), INTERVAL 2 DAY)),
('Revise JDBC', 'Review PreparedStatement and ResultSet', 'Pending', 'Medium', DATE_ADD(CURDATE(), INTERVAL 4 DAY)),
('Update resume', 'Add project details to resume', 'Completed', 'Low', CURDATE());