# Project Theory

## Problem
Airlines need one reliable place to manage flights, passengers, bookings, and staff. The main challenge is keeping seat data correct, so a flight is never overbooked and no seat goes to two people.

## How It Works
Example: booking a ticket.

1. The user logs in, and `Main` opens the menu for their role.
2. `UserMenu` asks for a flight and passenger.
3. `BookingService` checks that the passenger belongs to this user.
4. It starts a transaction and takes one seat from the flight.
5. It confirms that the passenger is not already on this flight.
6. It finds the lowest free seat, generates a PNR, and saves the reservation.
7. It commits the transaction. If any step fails, it rolls everything back.

## Architecture
The project uses a layered design:

| Layer | Package | Job |
|---|---|---|
| UI | `ui` | Shows menus and reads input |
| Service | `service` | Applies business rules such as booking and login |
| DAO | `dao` | Runs SQL queries |
| Model | `model` | Holds data |
| Database | `db` | Opens MySQL connections |

Each layer has one job. For example, the menus contain no SQL, so a web interface could reuse the service and DAO layers.

## Database Design
| Table | Stores |
|---|---|
| `users` | Login details and role |
| `flights` | Route, times, seats, and price |
| `passengers` | Traveller details, linked to the user who added them |
| `reservations` | Links a flight to a passenger, with seat, PNR, and status |
| `staff` | Employee details |

Relationships:
- One user can add many passengers.
- One flight can have many reservations.
- One passenger can have many reservations.

The design is normalized, so `reservations` stores only IDs instead of copying flight or passenger details.

Constraints protect the data even if the Java code has a bug:
- `PRIMARY KEY` identifies each row.
- `FOREIGN KEY` blocks deleting a flight or passenger that has reservations.
- `UNIQUE` prevents duplicate usernames, flight numbers, passports, and PNRs.
- `UNIQUE (flight_id, seat_number)` prevents two people holding one seat.
- `CHECK` rejects invalid data, such as arrival before departure.

## Key Concepts
- **JDBC:** Java's standard API for talking to databases. The app opens a `Connection`, prepares a statement, runs it, and reads a `ResultSet`.
- **PreparedStatement:** sends user input separately from the SQL, which prevents SQL injection.
- **Transaction:** a group of operations that all succeed or all fail. `setAutoCommit(false)` starts one, `commit()` saves it, and `rollback()` undoes it.
- **DAO pattern:** keeps SQL in dedicated classes, separate from business logic.
- **Password hashing:** PBKDF2 with a random salt stores a one-way hash, not the password. Identical passwords produce different hashes.
- **Role-based access control:** `Main` checks the role before opening a menu. User queries also filter by user ID, so users can reach only their own records.

## Challenges
- **Two users booking the last seat:** the seat is taken with one atomic query: `UPDATE ... SET available_seats = available_seats - 1 WHERE available_seats > 0`. MySQL locks the row, so the second user sees zero seats and the booking fails cleanly.
- **Reusing cancelled seats:** a cancelled reservation sets `seat_number` to `NULL`. The `UNIQUE` key allows many `NULL` values, so booking history stays and the seat can be booked again.
- **Changing a flight's capacity:** the update keeps the number of booked seats the same and is refused if the new total is lower than that number.

## Future Improvements
- Web interface using Spring Boot
- Connection pooling with HikariCP
- Seat map and seat classes
- Payment and email confirmations
- Automated tests with JUnit
