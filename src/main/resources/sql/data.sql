-- Insert into user_accounts
INSERT INTO user_accounts (email, password, status) VALUES
                                                ('geetika@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui','APPROVED'),
                                                ('admin@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui','APPROVED'),
                                                ('admin2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'PENDING'),
                                                ('tech1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'),
                                                ('tech2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'PENDING'),
                                                ('customer1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('lzkolosova@gmail.com', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer3@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer4@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer5@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer6@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer7@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer8@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer9@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer10@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                ('customer11@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED');

-- the password for every account is test

-- Insert into super_admins (using user_id from user_accounts)
INSERT INTO super_admins (id) VALUES
                                                      (1);

-- Insert into admins
INSERT INTO admins (id, name, phone_number, created_date, surname) VALUES
                                                                            (2, 'Admin One', '1234567890', '2025-03-10', 'Surname1'),
                                                                            (3, 'Admin Two', '0987654321', '2025-03-10', 'Surname2');
-- Insert into locations
INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                              ( '123 Main St', 'Cityville', 'Shop A', '12345'),
                                                              ( '456 Market St', 'Townsville', 'Shop B', '54321'),
                                                              ('789 Elm St', 'Villagetown', 'Shop C', '67890'),
                                                              ('321 Oak St', 'Hamletsville', 'Shop D', '09876');

-- Insert into technicians
INSERT INTO technicians (id, name, phone_number, admin_id, created_date, surname, location_id) VALUES
                                                                                           (4, 'Tech One', '9876543210', 3, '2025-03-10', 'TechnicianSurname', 1),
                                                                                           (5, 'Tech Two', '8765432109', 2, '2025-03-10', 'TechnicianSurname2', 2);

-- Insert into customers
INSERT INTO customers (id, name, phone_number, technician_id, created_date, surname) VALUES
                                                                                              (6, 'Customer1', '5551234567', 4, '2025-03-10', 'Cust'),
                                                                                              (7, 'Customer2', '4449876543', 5, '2025-03-10', 'Cust2'),
                                                                                              (8, 'Customer3', '4449876543', 5, '2025-03-10', 'Cust2'),
                                                                                              (9, 'Customer4', '4449876543', 5, '2025-03-10', 'Cust4'),
                                                                                              (10, 'Customer5', '4449876543', 4, '2025-03-10', 'Cust2'),
                                                                                              (11, 'Customer6', '4449876543', 4, '2025-03-10', 'Cust2'),
                                                                                              (12, 'Customer7', '4449876543', 5, '2025-03-10', 'Cust7'),
                                                                                              (13, 'Customer8', '4449876543', 4, '2025-03-10', 'Cust2'),
                                                                                              (14, 'Customer9', '4449876543', 5, '2025-03-10', 'Cust2'),
                                                                                              (15, 'Customer10', '4449876543', 5, '2025-03-10', 'Cust2'),
                                                                                              (16, 'Customer11', '4449876543', 5, '2025-03-10', 'Cust2');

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
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 7),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 8),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 9),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 10),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 11),
                                                                                  ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 12);

-- -- Insert into bikes
-- INSERT INTO bikes ( brand, description, motor_type, bench_id, customer_id) VALUES
--                                                                                ( 'Yamaha', 'Sport Bike', 'Motorcycle', 1, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17),
--                                                                                ( 'Honda', 'Cruiser Bike', 'Motorcycle', 2, 17);

-- Insert into test_types
INSERT INTO test_types (test_name) VALUES
                                                     ( 'Brake Test'),
                                                     ('Engine Test');

INSERT INTO test_type_benches(bench_id, test_type_id) VALUES
                                                          (1,1),
                                                          (2,2),
                                                          (3,1);


-- Insert into test_criterias
INSERT INTO test_criterias ( criteria, units) VALUES
                                                                                ( 'Brake Force',  'N'),
                                                                                ( 'Engine Power',  'HP');

-- Insert into test_type_criterias
INSERT INTO test_type_criterias (test_criteria_id, test_type_id) VALUES
                                                                     (1, 1),
                                                                     (2, 2);

-- Insert into test_results with correct test_execution_id
-- Insert into test_executions first to ensure ID 5 exists
INSERT INTO test_executions (id, test_type_id) VALUES (5, 1);

INSERT INTO test_executions (id, test_type_id) VALUES (3, 2);



-- Now insert into test_results with the existing test_execution_id
INSERT INTO test_results (value, test_criteria_id, test_execution_id) VALUES
                                                                          ('1500', 1, 5),
                                                                          ('200', 2, 5);
-- Insert into test_types (for the STRESS test type)
INSERT INTO test_types (test_name) VALUES
    ('STRESS'),('FAST'),('EFFICIENT'),('MANUAL');

-- Insert into test_criterias
INSERT INTO test_criterias (criteria, units) VALUES
                                                 ('timestamp', NULL),
                                                 ('batteryVoltage', 'V'),
                                                 ('batteryCurrent', 'A'),
                                                 ('batteryCapacity', 'Ah'),
                                                 ('batteryTemperatureCelsius', '°C'),
                                                 ('chargeStatus', NULL),
                                                 ('assistanceLevel', NULL),
                                                 ('torqueCrankNm', 'Nm'),
                                                 ('bikeWheelSpeedKmh', 'km/h'),
                                                 ('cadanceRpm', 'rpm'),
                                                 ('engineRpm', 'rpm'),
                                                 ('enginePowerWatt', 'W'),
                                                 ('wheelPowerWatt', 'W'),
                                                 ('rollTorque', 'Nm'),
                                                 ('loadcellN', 'N'),
                                                 ('rolHz', 'Hz'),
                                                 ('horizontalInclination', '°'),
                                                 ('verticalInclination', '°'),
                                                 ('loadPower', 'W'),
                                                 ('statusPlug', NULL);

-- Insert into test_type_criterias (assuming test_type_id = 1 for STRESS)
INSERT INTO test_type_criterias (test_type_id, test_criteria_id) VALUES
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'timestamp')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'batteryVoltage')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'batteryCurrent')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'batteryCapacity')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'batteryTemperatureCelsius')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'chargeStatus')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'assistanceLevel')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'torqueCrankNm')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'bikeWheelSpeedKmh')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'cadanceRpm')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'engineRpm')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'enginePowerWatt')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'wheelPowerWatt')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'rollTorque')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'loadcellN')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'rolHz')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'horizontalInclination')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'verticalInclination')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'loadPower')),
                                                                     (1, (SELECT id FROM test_criterias WHERE criteria = 'statusPlug'));



-- Insert into test_results with random values for test_execution_id = 3
INSERT INTO test_results (value, test_criteria_id, test_execution_id) VALUES
                                                                          ('2023-03-31T12:34:56', (SELECT id FROM test_criterias WHERE criteria = 'timestamp'), 3),  -- Timestamp
                                                                          ('50.5', (SELECT id FROM test_criterias WHERE criteria = 'batteryVoltage'), 3),  -- batteryVoltage (V)
                                                                          ('10.3', (SELECT id FROM test_criterias WHERE criteria = 'batteryCurrent'), 3),  -- batteryCurrent (A)
                                                                          ('20.5', (SELECT id FROM test_criterias WHERE criteria = 'batteryCapacity'), 3),  -- batteryCapacity (Ah)
                                                                          ('30.2', (SELECT id FROM test_criterias WHERE criteria = 'batteryTemperatureCelsius'), 3),  -- batteryTemperatureCelsius (°C)
                                                                          ('Charging', (SELECT id FROM test_criterias WHERE criteria = 'chargeStatus'), 3),  -- chargeStatus
                                                                          ('Level 2', (SELECT id FROM test_criterias WHERE criteria = 'assistanceLevel'), 3),  -- assistanceLevel
                                                                          ('5.4', (SELECT id FROM test_criterias WHERE criteria = 'torqueCrankNm'), 3),  -- torqueCrankNm (Nm)
                                                                          ('35.7', (SELECT id FROM test_criterias WHERE criteria = 'bikeWheelSpeedKmh'), 3),  -- bikeWheelSpeedKmh (km/h)
                                                                          ('85', (SELECT id FROM test_criterias WHERE criteria = 'cadanceRpm'), 3),  -- cadanceRpm (rpm)
                                                                          ('1500', (SELECT id FROM test_criterias WHERE criteria = 'engineRpm'), 3),  -- engineRpm (rpm)
                                                                          ('2500', (SELECT id FROM test_criterias WHERE criteria = 'enginePowerWatt'), 3),  -- enginePowerWatt (W)
                                                                          ('2200', (SELECT id FROM test_criterias WHERE criteria = 'wheelPowerWatt'), 3),  -- wheelPowerWatt (W)
                                                                          ('8.2', (SELECT id FROM test_criterias WHERE criteria = 'rollTorque'), 3),  -- rollTorque (Nm)
                                                                          ('100', (SELECT id FROM test_criterias WHERE criteria = 'loadcellN'), 3),  -- loadcellN (N)
                                                                          ('60', (SELECT id FROM test_criterias WHERE criteria = 'rolHz'), 3),  -- rolHz (Hz)
                                                                          ('5.5', (SELECT id FROM test_criterias WHERE criteria = 'horizontalInclination'), 3),  -- horizontalInclination (°)
                                                                          ('3.2', (SELECT id FROM test_criterias WHERE criteria = 'verticalInclination'), 3),  -- verticalInclination (°)
                                                                          ('2200', (SELECT id FROM test_criterias WHERE criteria = 'loadPower'), 3),  -- loadPower (W)
                                                                          ('Plugged In', (SELECT id FROM test_criterias WHERE criteria = 'statusPlug'), 3);  -- statusPlug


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