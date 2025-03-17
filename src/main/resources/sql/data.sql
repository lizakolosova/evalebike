-- Insert into super_admins
INSERT INTO super_admins (email, name, password, surname) VALUES
( 'admin@kdg.be', 'Jonathan', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'Something'),
        ( 'admin2@kdg.be', 'Alice', 'test123', 'Admin2');

-- Insert into admins
INSERT INTO admins (name, email, password, phone_number, super_admin_id, created_date, surname) VALUES
                                                                                                        ('Admin One', 'admin1@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '1234567890', 1, '2025-03-10', 'AdminSurname'),
                                                                                                        ('Admin Two', 'admin2@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '0987654321', 2, '2025-03-10', 'AdminSurname2');

-- Insert into technicians
INSERT INTO technicians ( name, email, password, phone_number, admin_id, created_date, surname) VALUES
                                                                                                       ('Tech One', 'tech1@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '9876543210',  1, '2025-03-10', 'TechnicianSurname'),
                                                                                                       ('Tech Two', 'tech2@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '8765432109', 2, '2025-03-10', 'TechnicianSurname2');

-- Insert into customers
INSERT INTO customers ( name, email, password, phone_number, technician_id, created_date, surname) VALUES
                                                                                                          ( 'Customer One', 'customer1@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '5551234567',  1, '2025-03-10', 'Cust'),
                                                                                                          ( 'Customer Two', 'customer2@example.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', '4449876543', 2, '2025-03-10', 'Cust2');

-- Insert into locations
INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                                  ( '123 Main St', 'Cityville', 'Shop A', '12345'),
                                                                  ( '456 Market St', 'Townsville', 'Shop B', '54321');

-- Insert into admin_locations
INSERT INTO admin_locations ( admin_id, location_id) VALUES
                                                            ( 1, 1),
                                                            ( 2, 2);

-- Insert into benches
INSERT INTO benches (location_id) VALUES
                                          ( 1),
                                          ( 2);

-- Insert into technician_benches
INSERT INTO technician_benches ( bench_id, technician_id) VALUES
                                                                 ( 1, 1),
                                                                 (2, 2);

-- Insert into bikes
INSERT INTO bikes ( brand, description, motor_type, bench_id, customer_id) VALUES
                                                                                  ( 'Yamaha', 'Sport Bike', 'Motorcycle', 1, 1),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 2);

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