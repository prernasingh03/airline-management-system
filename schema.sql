CREATE DATABASE IF NOT EXISTS airline_db;
USE airline_db;

CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE flights (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    flight_number   VARCHAR(10)   NOT NULL UNIQUE,
    origin          VARCHAR(60)   NOT NULL,
    destination     VARCHAR(60)   NOT NULL,
    departure_time  DATETIME      NOT NULL,
    arrival_time    DATETIME      NOT NULL,
    total_seats     INT           NOT NULL,
    available_seats INT           NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_flight_times CHECK (arrival_time > departure_time),
    CONSTRAINT chk_flight_seats CHECK (total_seats > 0 AND available_seats BETWEEN 0 AND total_seats),
    CONSTRAINT chk_flight_price CHECK (price >= 0)
);

CREATE TABLE passengers (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    full_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    passport_number VARCHAR(20)  NOT NULL UNIQUE,
    CONSTRAINT fk_passenger_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- A cancelled reservation sets seat_number to NULL. The UNIQUE key allows many
-- NULLs, so the seat can be booked again but never held by two people at once.
CREATE TABLE reservations (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    pnr          CHAR(6) NOT NULL UNIQUE,
    flight_id    INT     NOT NULL,
    passenger_id INT     NOT NULL,
    booked_by    INT     NOT NULL,
    seat_number  INT     NULL,
    status       ENUM('CONFIRMED', 'CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
    booked_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_flight FOREIGN KEY (flight_id) REFERENCES flights(id),
    CONSTRAINT fk_reservation_passenger FOREIGN KEY (passenger_id) REFERENCES passengers(id),
    CONSTRAINT fk_reservation_user FOREIGN KEY (booked_by) REFERENCES users(id),
    CONSTRAINT uq_flight_seat UNIQUE (flight_id, seat_number)
);

CREATE TABLE staff (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    designation VARCHAR(50)  NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    phone       VARCHAR(20)  NOT NULL
);
