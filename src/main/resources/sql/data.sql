TRUNCATE TABLE customers RESTART IDENTITY CASCADE;
TRUNCATE TABLE technicians RESTART IDENTITY CASCADE;
TRUNCATE TABLE admins RESTART IDENTITY CASCADE;
TRUNCATE TABLE super_admins RESTART IDENTITY CASCADE;





INSERT INTO super_admins (email, name, password, surname)
VALUES
    ('admin2@kdg.be', 'Alice', 'test123', 'Admin2');


-- TRUNCATE TABLE super_admins RESTART IDENTITY CASCADE;

-- Insert into admins after super_admins
INSERT INTO admins (name, email, password, phone_number, super_admin_id, created_date, surname)
VALUES
    ('Admin One', 'admin1@example.com', 'hashed_password', '1234567890', 1, '2025-03-10', 'AdminSurname'),
    ('Admin Two', 'admin2@example.com', 'hashed_password', '0987654321', 1, '2025-03-10', 'AdminSurname2');

-- reset the table and auto-increment ID
-- TRUNCATE TABLE admins RESTART IDENTITY CASCADE;

-- Insert technician (ensuring only one admin_id is used)
INSERT INTO technicians (name, email, password, phone_number, admin_id, created_date, surname)
SELECT 'Tech One', 'tech1@example.com', 'hashed_password', '9876543210', id, '2025-03-10', 'TechnicianSurname'
FROM admins WHERE email = 'admin1@example.com' LIMIT 1;

-- Insert into customers (assign multiple customers to the same technician)
INSERT INTO customers (name, email, password, phone_number, technician_id, created_date, surname)
VALUES
    ('Customer One', 'customer1@example.com', 'hashed_password', '5551234567',
     (SELECT id FROM technicians WHERE email = 'tech1@example.com' LIMIT 1), '2025-03-10', 'Cust'),

    ('Customer Two', 'customer2@example.com', 'hashed_password', '4449876543',
     (SELECT id FROM technicians WHERE email = 'tech1@example.com' LIMIT 1), '2025-03-10', 'Cust2');


-- Insert into locations (No id field)
INSERT INTO locations (address, city, shop_name, zipcode)
VALUES
    ('123 Main St', 'Cityville', 'Shop A', '12345'),
    ('456 Market St', 'Townsville', 'Shop B', '54321');
