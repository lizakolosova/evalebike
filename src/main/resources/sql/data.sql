-- Insert into user_accounts
INSERT INTO user_accounts (email, password) VALUES
                                                ('geetika@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('admin@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('admin2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('tech1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('tech2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('customer1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('customer2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('cussftomer1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('customgsder2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('custoqwmer1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('sdfcustomer2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('tecsdah1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('tecweh2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('teqwch1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui'),
                                                ('tecfsdh2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui');


-- Insert into super_admins (using user_id from user_accounts)
INSERT INTO super_admins (id) VALUES
                                                      (1);

-- Insert into admins
INSERT INTO admins (id, name, phone_number, created_date, surname) VALUES
                                                                            (2, 'Admin One', '1234567890', '2025-03-10', 'Surname1'),
                                                                            (3, 'Admin Two', '0987654321', '2025-03-10', 'Surname2');

-- Insert into technicians
INSERT INTO technicians (id, name, phone_number, admin_id, created_date, surname) VALUES
                                                                                           (4, 'Tech One', '9876543210', 3, '2025-03-10', 'TechnicianSurname'),
                                                                                           (5, 'Tech Two', '8765432109', 2, '2025-03-10', 'TechnicianSurname2');

-- Insert into customers
-- Insert into customers (some have the same technician_id, some have the same surname)
INSERT INTO customers (id, name, phone_number, technician_id, created_date, surname) VALUES
                                                                                         (6, 'One', '5551234567', 4, '2025-03-10', 'Smith'),
                                                                                         (7, 'Two', '4449876543', 5, '2025-03-10', 'Johnson'),
                                                                                         (8, 'Three', '3335678901', 4, '2025-03-11', 'Smith'),
                                                                                         (9, 'Four', '2226789012', 5, '2025-03-11', 'Brown'),
                                                                                         (10, 'Five', '1117890123', 4, '2025-03-12', 'Davis'),
                                                                                         (11, 'Customer Six', '6663456789', 5, '2025-03-12', 'Johnson'),
                                                                                         (12, 'Customer Seven', '7774567890', 4, '2025-03-13', 'Wilson'),
                                                                                         (13, 'Customer Eight', '8885678901', 4, '2025-03-13', 'Davis'),
                                                                                         (14, 'Customer Nine', '9996789012', 5, '2025-03-14', 'Brown'),
                                                                                         (15, 'Customer Ten', '1237890123', 4, '2025-03-14', 'Johnson');

-- Insert into locations
INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                                  ( '123 Main St', 'Cityville', 'Shop A', '12345'),
                                                                  ( '456 Market St', 'Townsville', 'Shop B', '54321');

-- Insert into admin_locations
INSERT INTO admin_locations ( admin_id, location_id) VALUES
                                                            ( 2, 1),
                                                            ( 3, 2);

-- Insert additional benches
INSERT INTO benches (is_active, location_id) VALUES
                                                 (true, 1),  -- Active bench (location_id = 3)
                                                 (false, 2), -- Inactive bench (location_id = 3)
                                                 (true, 1),  -- Active bench (location_id = 4)
                                                 (false, 1), -- Inactive bench (location_id = 4)
                                                 (true, 2),  -- Active bench (location_id = 1)
                                                 (false, 2); -- Inactive bench (location_id = 2)

-- Insert into technician_benches
INSERT INTO technician_benches ( bench_id, technician_id) VALUES
                                                                 ( 1, 4),
                                                                 (2, 5);

-- Insert into bikes
INSERT INTO bikes ( brand, description, motor_type, bench_id, customer_id) VALUES
                                                                                  ( 'Yamaha', 'Sport Bike', 'Motorcycle', 1, 6),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 7);

-- Insert into test_types
INSERT INTO test_types ( test_name, bench_id) VALUES
                                                     ( 'Brake Test', 1),
                                                     ('Engine Test', 2);

-- Insert into test_criterias
INSERT INTO test_criterias ( criteria, result_type, units, test_type_id) VALUES
                                                                                ( 'Brake Force', 'integer', 'N', 1),
                                                                                ( 'Engine Power', 'integer', 'HP', 2);

-- Insert into test_type_criterias
INSERT INTO test_type_criterias (test_criteria_id, test_type_id) VALUES
                                                                     (1, 1),
                                                                     (2, 2);

-- Insert into test_results
INSERT INTO test_results (value, test_criteria_id) VALUES
                                                           ( '1500', 1),
                                                           ( '200', 2);

INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                              ('789 Elm St', 'Villagetown', 'Shop C', '67890'),
                                                              ('321 Oak St', 'Hamletsville', 'Shop D', '09876');



-- Insert additional error logs
INSERT INTO error_logs (description, error_date, bench_id) VALUES
                                                               ('Sensor malfunction', '2025-03-10 11:00:00', 1),
                                                               ('Power supply issue', '2025-03-11 16:45:00', 2),
                                                               ('Communication error', '2025-03-12 08:30:00', 3),
                                                               ('Calibration needed', '2025-03-14 13:20:00', 4),
                                                               ('Software crash', '2025-03-15 17:00:00', 5);


-- Insert additional activity logs
INSERT INTO activity_log (description, timestamp) VALUES
                                                      ('Test Bench 5 calibrated', '2025-03-14 10:15:00'),
                                                      ('Test Bench 6 repaired', '2025-03-14 12:30:00'),
                                                      ('Test Bench 7 updated', '2025-03-15 09:00:00'),
                                                      ('Test Bench 8 error resolved', '2025-03-15 14:00:00'),
                                                      ('Test Bench 3 maintenance', '2025-03-15 16:45:00');