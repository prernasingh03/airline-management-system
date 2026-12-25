# Airline Management  System

A Java and MySQL console application for managing flight schedules, bookings, passenger details, and staff information, with separate access for administrators and users.

## Features

**Administrators**
- Add, view, update, and delete flights
- Manage passengers, reservations, and staff
- Book tickets, change seats, and cancel any reservation

**Users**
- Register and log in
- Search upcoming flights
- Add passengers and book tickets
- View and cancel their own reservations

**System**
- Role-based access for administrators and users
- Salted password hashing with PBKDF2
- Transactions that keep seat counts and bookings in sync
- Automatic seat assignment and unique PNR codes
- Prepared statements to prevent SQL injection

## Tech Stack
Java 17, MySQL 8, JDBC, Maven

## Setup
You need [JDK 17 or newer](https://adoptium.net), [MySQL](https://dev.mysql.com/downloads/installer/), and [IntelliJ IDEA Community](https://www.jetbrains.com/idea/download/).

1. Clone this repository.
2. Open `database/schema.sql` in MySQL Workbench and run it.
3. Copy `config.properties.example` to a new file named `config.properties`.
4. Replace `YOUR_MYSQL_PASSWORD` in `config.properties` with your MySQL password.
5. Open the project folder in IntelliJ and wait for it to load the Maven dependencies.
6. Open `src/main/java/com/airline/Main.java` and click **Run**.

If you have Maven installed, you can run it from the terminal instead:

```bash
mvn compile exec:java
```

On the first run, the app asks you to create the administrator account.

## Project Structure
```text
airline-management-system/
├── database/schema.sql          # Tables and constraints
├── docs/theory.md               # How the project works
└── src/main/java/com/airline/
    ├── Main.java                # Login and role check
    ├── db/                      # MySQL connection
    ├── model/                   # Data classes
    ├── dao/                     # SQL queries
    ├── service/                 # Login and booking rules
    └── ui/                      # Console menus
```

See [docs/theory.md](docs/theory.md) for how the project works.

## Author
Prerna Singh
