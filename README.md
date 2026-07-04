# ✈️ Goated Airlines

A console-based airline reservation system built with **Java 21, JDBC, Maven, and MySQL 8**.

Goated Airlines demonstrates a complete airline booking workflow, including user authentication, flight search, seat selection, passenger management, booking creation, simulated payments, and e-ticket generation.

This repository represents **Goated Airlines v1.0**, the first stable and working version of the project.

---

## 🚀 Features

- User registration and login
- BCrypt password hashing
- Flight search by route and journey date
- Airport listing
- Flight selection
- Seat availability management
- Multiple seat classes
- Dynamic fare calculation
- Passenger information management
- Booking creation
- Unique PNR generation
- Simulated payment processing
- Multiple payment methods
- Transaction reference generation
- Booking confirmation
- E-ticket generation
- Booking cancellation support
- User dashboard
- MySQL database integration
- Layered Java architecture

---

## 🎟️ Complete Booking Workflow

```text
Register / Login
        ↓
User Dashboard
        ↓
Search Flights
        ↓
Select Flight
        ↓
Select Seat
        ↓
Confirm Seat
        ↓
Enter Passenger Details
        ↓
Create Booking
        ↓
Complete Payment
        ↓
Confirm Booking
        ↓
Generate E-Ticket
```

---

## 🛠️ Tech Stack

| Technology | Usage |
| --- | --- |
| Java 21 | Core application development |
| JDBC | Database communication |
| MySQL 8 | Relational database |
| Maven | Dependency and build management |
| BCrypt | Password hashing |
| SLF4J | Logging |
| Logback | Logging implementation |
| IntelliJ IDEA | Development environment |

---

## 🏗️ Project Architecture

The application follows a layered architecture.

```text
Console Layer
      ↓
Service Layer
      ↓
Repository Layer
      ↓
Mapper Layer
      ↓
MySQL Database
```

### Package Structure

```text
src/main/java/com/goatedairlines
│
├── app
│   ├── AirportConsole.java
│   ├── AuthenticationConsole.java
│   ├── FlightSearchConsole.java
│   ├── Main.java
│   ├── PassengerConsole.java
│   ├── PaymentConsole.java
│   ├── SeatSelectionConsole.java
│   ├── TicketGenerator.java
│   └── UserDashboard.java
│
├── config
│   └── DatabaseConnection.java
│
├── database
│   ├── schema.sql
│   ├── seed_airports.sql
│   ├── seed_flights.sql
│   └── seed_seats.sql
│
├── enums
│
├── mapper
│
├── model
│
├── repository
│   ├── impl
│   └── interfaces
│
├── service
│   ├── impl
│   └── interfaces
│
└── util
    ├── ConsoleInput.java
    ├── PasswordUtil.java
    ├── PnrGenerator.java
    └── SeatSeeder.java
```

---

## 🗄️ Database Design

The application uses **MySQL 8**.

Database name:

```text
goated_airlines_db
```

### Main Tables

```text
airports
users
flights
seats
bookings
booking_passengers
payments
tickets
```

### Core Relationships

```text
User
  │
  └── Booking
        │
        ├── Flight
        │
        ├── Booking Passenger
        │       │
        │       └── Seat
        │
        ├── Payment
        │
        └── Ticket
```

---

## 💺 Seat Classes

Goated Airlines supports multiple seat classes.

| Seat Class | Fare |
| --- | --- |
| Economy | Base Fare |
| Premium Economy | Increased Fare |
| Business | Premium Fare |
| First Class | Highest Fare |

The final seat fare is calculated dynamically using the flight base fare and the selected seat's price multiplier.

---

## 💳 Payment Methods

Goated Airlines v1.0 includes simulated payment processing.

Supported payment methods:

- UPI
- Credit Card
- Debit Card
- Net Banking

Successful payments generate a unique transaction reference.

Example:

```text
TXN76EB5CA96633
```

> **Note:** Payment processing is simulated for educational and demonstration purposes. No real payment gateway is integrated.

---

## 🎫 E-Ticket Generation

After successful payment, the system generates an e-ticket containing:

- Ticket Number
- PNR
- Passenger Name
- Passenger Age
- Gender
- Passenger Type
- Flight Number
- Departure Airport
- Arrival Airport
- Departure Time
- Arrival Time
- Seat Number
- Seat Class
- Fare Paid
- Booking Time
- Ticket Issue Time

### Example Ticket Output

```text
========================================
        E-TICKET / BOARDING PASS
========================================
Ticket No.     : TKTXXXXXXXXXX
PNR            : XXXXXXXXXX
----------------------------------------
Passenger      : Passenger Name
Age / Gender   : 21 / MALE
Passenger Type : ADULT
----------------------------------------
Flight         : GA101
From           : Indira Gandhi International Airport (DEL)
To             : Chhatrapati Shivaji Maharaj International Airport (BOM)
Departure      : 15-08-2026 09:00
Arrival        : 15-08-2026 11:10
----------------------------------------
Seat           : 11A (ECONOMY)
Fare Paid      : ₹4999.00
========================================
   Thank you for flying Goated Airlines!
========================================
```

---

## ⚙️ Prerequisites

Before running the application, install:

- Java Development Kit 21
- MySQL 8
- Maven
- Git

Verify Java:

```bash
java -version
```

Verify Maven:

```bash
mvn -version
```

---

## 📥 Clone the Repository

```bash
git clone https://github.com/Swapnil-code-maker/goated-airlines.git
```

Navigate to the project directory:

```bash
cd goated-airlines
```

---

## 🗃️ Database Setup

Create the database:

```sql
CREATE DATABASE goated_airlines_db;
```

Select the database:

```sql
USE goated_airlines_db;
```

Run the SQL files in the following order:

```text
1. schema.sql
2. seed_airports.sql
3. seed_flights.sql
4. seed_seats.sql
```

The SQL files are available at:

```text
src/main/java/com/goatedairlines/database/
```

---

## 🔐 Database Configuration

The real database credentials file is intentionally excluded from Git.

Copy:

```text
src/main/resources/database.properties.example
```

Create a new file named:

```text
src/main/resources/database.properties
```

Configure your local MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/goated_airlines_db
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

> Never commit `database.properties` because it contains local database credentials.

---

## ▶️ Running the Application

### IntelliJ IDEA

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Allow Maven to download project dependencies.
4. Configure `database.properties`.
5. Set up the MySQL database.
6. Open `Main.java`.
7. Run the application.

Main class:

```text
src/main/java/com/goatedairlines/app/Main.java
```

### Compile with Maven

```bash
mvn clean compile
```

Run `Main.java` from your IDE after compilation.

---

## 🧪 Demo Flight Data

The seeded database contains demo flights for testing.

A verified demo search is:

```text
Departure Airport ID : 1
Arrival Airport ID   : 2
Journey Date         : 15-08-2026
```

The search returns demo flights including:

```text
GA101
GA102
```

Demo data is intended only for project testing and demonstration.

---

## 🔒 Security

User passwords are not stored as plain text.

The application uses **BCrypt password hashing** before storing user credentials in MySQL.

Local database credentials are excluded from version control through `.gitignore`.

---

## ✅ Version 1.0 Status

Goated Airlines v1.0 is a stable console-based airline reservation system.

The complete booking workflow has been manually tested.

| Module | Status |
| --- | --- |
| Registration | ✅ Working |
| Login | ✅ Working |
| Flight Search | ✅ Working |
| Flight Selection | ✅ Working |
| Seat Selection | ✅ Working |
| Passenger Details | ✅ Working |
| Booking Creation | ✅ Working |
| Payment | ✅ Working |
| Ticket Generation | ✅ Working |
| MySQL Integration | ✅ Working |

---

## 🔮 Version 2.0 Roadmap

Goated Airlines is being evolved into a modern full-stack web application.

### Planned Backend Stack

- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- Flyway
- MySQL
- Swagger / OpenAPI

### Planned Frontend Stack

- React
- TypeScript
- Tailwind CSS
- TanStack Query
- Axios
- React Hook Form
- Zod
- Framer Motion

### Planned Features

- REST APIs
- JWT authentication
- Role-based authorization
- Multi-passenger booking
- One PNR for multiple passengers
- Interactive seat map
- Booking history
- Profile management
- Booking cancellation
- Admin dashboard
- Flight management
- User management
- Professional responsive airline UI

---

## 🎯 Project Purpose

Goated Airlines was built to strengthen practical understanding of:

- Core Java
- Object-Oriented Programming
- JDBC
- MySQL
- Relational database design
- Layered architecture
- Repository pattern
- Service layer design
- Authentication
- Password security
- Booking lifecycle management
- Payment workflow design
- Git and GitHub

---

## 👨‍💻 Author

**Swapnil Soni**

Computer Science Engineering Student

GitHub: **Swapnil-code-maker**

---

## ⚠️ Disclaimer

Goated Airlines is an educational software project.

It is not affiliated with any real airline.

Payment processing is simulated and no real financial transactions are performed.

---

## ⭐ Support

If you find this project useful, consider giving the repository a star ⭐

---

**Goated Airlines v1.0 — From a console booking workflow to a future full-stack airline platform. ✈️**
