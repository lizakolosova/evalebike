INSERT INTO super_admins ( email, name, password, surname)
VALUES ('admin@kdg.be', 'Jonathan', 'test', 'Something');


-- Insert additional locations
INSERT INTO locations (address, city, shop_name, zipcode) VALUES
                                                              ('789 Elm St', 'Villagetown', 'Shop C', '67890'),
                                                              ('321 Oak St', 'Hamletsville', 'Shop D', '09876');

-- Insert additional benches
INSERT INTO benches (is_active, location_id) VALUES
                                                 (true, 1),  -- Active bench (location_id = 3)
                                                 (false, 2), -- Inactive bench (location_id = 3)
                                                 (true, 1),  -- Active bench (location_id = 4)
                                                 (false, 1), -- Inactive bench (location_id = 4)
                                                 (true, 2),  -- Active bench (location_id = 1)
                                                 (false, 2); -- Inactive bench (location_id = 2)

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

-- Query to check the inserted data
SELECT * FROM locations;
SELECT * FROM benches;
SELECT * FROM error_logs;
SELECT * FROM activity_log;