-- OPTIONAL: the app creates all of this automatically. Use only for manual setup / reference.
-- If you ran the OLD version of this project, run this first:  DROP DATABASE theatre_booking_db;
CREATE DATABASE IF NOT EXISTS theatre_booking_db;
USE theatre_booking_db;

CREATE TABLE IF NOT EXISTS Movies (
    MovieID INT AUTO_INCREMENT PRIMARY KEY,
    MovieName VARCHAR(100) NOT NULL UNIQUE,
    Genre VARCHAR(50),
    DurationMinutes INT
);
CREATE TABLE IF NOT EXISTS MovieShows (
    ShowID INT AUTO_INCREMENT PRIMARY KEY,
    MovieID INT NOT NULL,
    AudiNumber INT NOT NULL,
    ShowDate DATE NOT NULL,
    ShowTime VARCHAR(20) NOT NULL,
    CONSTRAINT uk_audi_date_time UNIQUE (AudiNumber, ShowDate, ShowTime),
    CONSTRAINT fk_show_movie FOREIGN KEY (MovieID) REFERENCES Movies(MovieID)
);
CREATE TABLE IF NOT EXISTS TheatreBookings (
    BookingID INT AUTO_INCREMENT PRIMARY KEY,
    CustomerName VARCHAR(100) NOT NULL,
    ShowID INT NOT NULL,
    SeatType VARCHAR(20) NOT NULL,
    SeatsBooked INT NOT NULL,
    UnitPrice DECIMAL(10,2) NOT NULL,
    TotalAmount DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_seats CHECK (SeatsBooked > 0),
    CONSTRAINT fk_booking_show FOREIGN KEY (ShowID) REFERENCES MovieShows(ShowID)
);
CREATE TABLE IF NOT EXISTS Managers (
    ManagerID INT AUTO_INCREMENT PRIMARY KEY,
    Email VARCHAR(150) NOT NULL UNIQUE,
    PasswordHash VARCHAR(100) NOT NULL
);
