INSERT INTO user_accounts (email, password, status) VALUES
                                                        ('geetika@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui','APPROVED'),
                                                        ('admin@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui','APPROVED'),
                                                        ('admin2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'PENDING'),
                                                        ('tech1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'),
                                                        ('tech2@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'PENDING'),
                                                        ('customer1@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                        ('emran@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                        ('josh@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
                                                        ('somerealisticname@kdg.be', '$2a$12$SkMa5XxydmIJIeTw6N3SHuQt7N64eXgXJNWpImMa4dbcXKPRbj4ui', 'APPROVED'), -- Customer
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
                                                                       (2, 'Anna', '1234567890', '2025-03-10', 'Miller'),
                                                                       (3, 'James', '0987654321', '2025-03-10', 'Thompson');

-- Insert into locations
INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                              ('123 Main St', 'Cityville', 'Urban Bikes', '12345'),
                                                              ('456 Market St', 'Townsville', 'Cycle World', '54321'),
                                                              ('789 Elm St', 'Villagetown', 'Pedal Point', '67890'),
                                                              ('321 Oak St', 'Hamletsville', 'Bike Garage', '09876');

UPDATE locations SET admin_id = 2 WHERE id = 1;
UPDATE locations SET admin_id = 3 WHERE id = 2;
UPDATE locations SET admin_id = 2 WHERE id = 3;
UPDATE locations SET admin_id = 2 WHERE id = 4;

-- Insert into technicians
INSERT INTO technicians (id, name, phone_number, created_date, surname, location_id) VALUES
                                                                                         (4, 'Lucas', '9876543210',  '2025-03-10', 'Foster', 1),
                                                                                         (5, 'Emily', '8765432109',  '2025-03-10', 'Reed', 2);

-- Insert into customers
INSERT INTO customers (id, name, phone_number, created_date, surname) VALUES
                                                                          (6, 'Oliver', '5551234567', '2025-03-10', 'Smith'),
                                                                          (7, 'Sophia', '4449876543',  '2025-03-10', 'Johnson'),
                                                                          (8, 'Ethan', '4449876543',  '2025-03-10', 'White'),
                                                                          (9, 'Isabella', '4449876543',  '2025-03-10', 'Davis'),
                                                                          (10, 'Liam', '4449876543',  '2025-03-10', 'Moore'),
                                                                          (11, 'Chloe', '4449876543',  '2025-03-10', 'Taylor'),
                                                                          (12, 'Noah', '4449876543',  '2025-03-10', 'Anderson'),
                                                                          (13, 'Ava', '4449876543',  '2025-03-10', 'Thomas'),
                                                                          (14, 'William', '4449876543',  '2025-03-10', 'Jackson'),
                                                                          (15, 'Mia', '4449876543',  '2025-03-10', 'Martin'),
                                                                          (16, 'Benjamin', '4449876543',  '2025-03-10', 'Lee');


-- Example join table (many-to-many between technicians and customers)
INSERT INTO customer_technicians (technician_id, customer_id) VALUES
                                                                  (4, 6),
                                                                  (5, 7),
                                                                  (5, 8),
                                                                  (5, 9),
                                                                  (4, 10),
                                                                  (4, 11),
                                                                  (5, 12),
                                                                  (4, 13),
                                                                  (5, 14),
                                                                  (5, 15),
                                                                  (5, 16);



-- Insert additional benches
INSERT INTO benches (is_active, location_id) VALUES
                                                 (true, 1),  -- Active bench (location_id = 3)
                                                 (false, 2), -- Inactive bench (location_id = 3)
                                                 (true, 1),  -- Active bench (location_id = 4)
                                                 (false, 1), -- Inactive bench (location_id = 4)
                                                 (true, 2),  -- Active bench (location_id = 1)
                                                 (false, 2); -- Inactive bench (location_id = 2)

-- Insert into bike_inspection_results (for each bike)
-- Values are integers corresponding to the descriptive strings:
-- 0/1: - (Very Bad), 2: - (Bad), 3: **** (Neutral), 4: + (Good), 5: ++ (Very Good), 6: n.v.t (Not Applicable)
INSERT INTO bikes (brand, description, motor_type, customer_id, battery_capacity, max_support, engine_power_max, engine_power_nominal, engine_torque, vibration_min, vibration_max) VALUES
                                                                                                                                                                                        ('Yamaha', 'YZF-R1 Sport Bike - Agile and Fast', 'Motorcycle', 6, 4.2, 4.5, 4.8, 4.0, 4.1, 0.1, 0.5),
                                                                                                                                                                                        ('Honda', 'CBR600RR Race Bike - Precision Handling', 'Motorcycle',  7, 3.8, 4.2, 4.5, 3.8, 3.9, 0.15, 0.6),
                                                                                                                                                                                        ('Suzuki', 'GSX-R750 Street Bike - Balanced Performance', 'Motorcycle',  8, 4.0, 4.3, 4.6, 3.9, 4.0, 0.12, 0.55);
-- Insert into bike_inspection_results (for each bike)
-- Values are integers corresponding to the descriptive strings:
-- 0/1: - (Very Bad), 2: - (Bad), 3: **** (Neutral), 4: + (Good), 5: ++ (Very Good), 6: n.v.t (Not Applicable)
INSERT INTO bike_inspection_results (bike_id, inspection_type, inspection_result) VALUES
                                                                                      (1, 'lightning', 4), (1, 'brake', 3), (1, 'tireQuality', 5), -- Bike 1: Good, Neutral, Very Good
                                                                                      (2, 'lightning', 3), (2, 'brake', 4), (2, 'tireQuality', 3), -- Bike 2: Neutral, Good, Neutral
                                                                                      (3, 'lightning', 5), (3, 'brake', 5), (3, 'tireQuality', 4);
-- Insert into bike_functional_checks
-- Ensure unique IDs for each check and link to respective bikes
INSERT INTO bike_functional_checks (bike_id, check_date) VALUES
                                                             (1, '2025-06-01 19:10:21.584318'),
                                                             (2, '2025-06-01 19:15:00.000000'),
                                                             (3, '2025-06-01 19:20:00.000000');

-- Insert into bike_component_statuses (for each check, all components included)
INSERT INTO bike_component_statuses (check_id, component, status) VALUES
-- Check ID 1 (Bike 1)
(1, 'REAR_LIGHT', 'WORKING'),
(1, 'REAR_BRAKE', 'WORKING'),
(1, 'DERAILLEUR_GEAR', 'WORKING'),
(1, 'DISPLAY', 'WORKING'),
(1, 'PHONE_HOLDER', 'WORKING'),
(1, 'HUB_GEAR', 'NOT_APPLICABLE'), -- Assuming not applicable if has derailleur
(1, 'FRONT_LIGHT', 'WORKING'),
(1, 'FRONT_BRAKE', 'WORKING'),
(1, 'SADDLE_SUSPENSION', 'WORKING'),

-- Check ID 2 (Bike 2)
(2, 'REAR_LIGHT', 'BROKEN'),
(2, 'REAR_BRAKE', 'WORKING'),
(2, 'DERAILLEUR_GEAR', 'WORKING'),
(2, 'DISPLAY', 'WORKING'),
(2, 'PHONE_HOLDER', 'NOT_APPLICABLE'),
(2, 'HUB_GEAR', 'NOT_APPLICABLE'),
(2, 'FRONT_LIGHT', 'WORKING'),
(2, 'FRONT_BRAKE', 'WORKING'),
(2, 'SADDLE_SUSPENSION', 'WORKING'),

-- Check ID 3 (Bike 3)
(3, 'REAR_LIGHT', 'WORKING'),
(3, 'REAR_BRAKE', 'WORKING'),
(3, 'DERAILLEUR_GEAR', 'NOT_APPLICABLE'),
(3, 'DISPLAY', 'WORKING'),
(3, 'PHONE_HOLDER', 'WORKING'),
(3, 'HUB_GEAR', 'WORKING'), -- Assuming has hub gear
(3, 'FRONT_LIGHT', 'WORKING'),
(3, 'FRONT_BRAKE', 'WORKING'),
(3, 'SADDLE_SUSPENSION', 'NOT_APPLICABLE');

-- Insert into test_types
INSERT INTO test_types (test_name) VALUES
                                                     ( 'Brake Test'),
                                                     ('Engine Test');


-- Insert into test_criterias
INSERT INTO test_criterias ( criteria, units) VALUES
                                                                                ( 'Brake Force',  'N'),
                                                                                ( 'Engine Power',  'HP');


-- Insert into test_results with correct test_execution_id
-- Insert into test_executions first to ensure ID 5 exists
INSERT INTO test_executions (id, test_type_id) VALUES (5, 1);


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



INSERT INTO error_logs (description, error_date, severity, status, bench_id)
VALUES
    ('Sensor malfunction', '2025-03-10 11:00:00', 'HIGH', 'NEW', 1),
    ('Power supply issue', '2025-03-11 16:45:00', 'MEDIUM', 'NEW', 2),
    ('Communication error', '2025-03-12 08:30:00', 'LOW', 'NEW', 3),
    ('Calibration needed', '2025-03-14 13:20:00', 'MEDIUM', 'NEW', 4),
    ('Software crash', '2025-03-15 17:00:00', 'CRITICAL', 'NEW', 5);


-- Insert additional activity logs
INSERT INTO activity_log (description, timestamp) VALUES
                                                      ('Test Bench 5 calibrated', '2025-03-14 10:15:00'),
                                                      ('Test Bench 6 repaired', '2025-03-14 12:30:00'),
                                                      ('Test Bench 7 updated', '2025-03-15 09:00:00'),
                                                      ('Test Bench 8 error resolved', '2025-03-15 14:00:00'),
                                                      ('Test Bench 3 maintenance', '2025-03-15 16:45:00');