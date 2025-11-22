-- resources/db/seed.sql
-- Sample data for testing (MySQL)
-- Note: Passwords are hashed using BCrypt (password: "admin123")

-- Insert sample users
INSERT INTO users (username, password_hash, role, full_name) VALUES 
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'Manager', 'System Administrator'),
('dispatcher1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'Dispatcher', 'John Dispatcher');

-- Insert sample drivers
INSERT INTO drivers (name, phone, license_number, status) VALUES 
('Michael Johnson', '555-0101', 'DL001234', 'Available'),
('Sarah Williams', '555-0102', 'DL001235', 'Available'),
('David Brown', '555-0103', 'DL001236', 'Available'),
('Emma Davis', '555-0104', 'DL001237', 'OffDuty'),
('James Wilson', '555-0105', 'DL001238', 'Available');

-- Insert sample vehicles
INSERT INTO vehicles (reg_number, capacity, status, color, current_x, current_y, speed) VALUES 
('ABC-123', 4, 'Idle', 'Blue', 100.0, 100.0, 2.0),
('XYZ-789', 6, 'Idle', 'Red', 200.0, 150.0, 2.0),
('DEF-456', 4, 'Idle', 'Green', 300.0, 200.0, 2.5),
('GHI-012', 8, 'Service', 'Yellow', 150.0, 250.0, 1.5),
('JKL-345', 4, 'Idle', 'White', 250.0, 100.0, 2.0);

-- Insert sample bookings
INSERT INTO bookings (passenger_name, passenger_contact, pickup_location_x, pickup_location_y, 
                      pickup_location_name, dropoff_location_x, dropoff_location_y, dropoff_location_name,
                      scheduled_time, seats, fare, status, assigned_driver_id, assigned_vehicle_id) VALUES 
('Alice Cooper', '555-1001', 100.0, 100.0, 'Downtown Mall', 400.0, 300.0, 'Airport', 
 DATE_ADD(NOW(), INTERVAL 1 HOUR), 2, 45.50, 'Pending', NULL, NULL),
('Bob Martin', '555-1002', 200.0, 150.0, 'Central Station', 350.0, 250.0, 'City Hospital', 
 DATE_ADD(NOW(), INTERVAL 2 HOUR), 1, 32.00, 'Confirmed', 1, 1),
('Carol Smith', '555-1003', 150.0, 200.0, 'Park Avenue', 300.0, 100.0, 'Business District', 
 DATE_ADD(NOW(), INTERVAL 3 HOUR), 3, 28.75, 'Pending', NULL, NULL),
('Daniel Lee', '555-1004', 300.0, 250.0, 'University Campus', 100.0, 150.0, 'Shopping Center', 
 DATE_SUB(NOW(), INTERVAL 1 DAY), 1, 38.00, 'Completed', 2, 2),
('Eve Anderson', '555-1005', 250.0, 100.0, 'Beach Resort', 200.0, 300.0, 'Mountain View', 
 DATE_SUB(NOW(), INTERVAL 2 DAY), 4, 65.00, 'Completed', 3, 3);

-- Insert sample trip logs for completed trips
INSERT INTO trip_logs (booking_id, vehicle_id, driver_id, start_time, end_time, distance, revenue) VALUES 
(4, 2, 2, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL -1 HOUR), 15.5, 38.00),
(5, 3, 3, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL -2 HOUR), 22.3, 65.00);