-- OPTIONAL. Run ONCE, only AFTER the app has started at least once (it creates movies and shows 1-63).
USE theatre_booking_db;
INSERT INTO TheatreBookings (CustomerName, ShowID, SeatType, SeatsBooked, UnitPrice, TotalAmount) VALUES
('Rahul Sharma', 1, 'GOLD',   2, 500.00, 1000.00),
('Priya Nair',   2, 'SILVER', 4, 300.00, 1200.00),
('Arjun Reddy',  3, 'BASE',   3, 200.00,  600.00),
('Sneha Patel',  4, 'ELITE',  2, 700.00, 1400.00),
('Karthik Iyer', 5, 'GOLD',   5, 500.00, 2500.00),
('Rahul Sharma', 10,'ELITE',  1, 700.00,  700.00);
