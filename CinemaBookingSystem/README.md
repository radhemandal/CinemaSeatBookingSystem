# 🎬 Cinema Seat Booking System

**University of Bedfordshire – BSc (Hons) Software Engineering**  
**Module:** Principle of Programming  
**Author:** Radhe Kumar Mandal | **Student ID:** 2541151

---

## 📁 Project Structure

```
CinemaBookingSystem/
├── src/
│   └── cinema/
│       ├── Main.java                    ← Application entry point
│       ├── db/
│       │   ├── DatabaseConnection.java  ← MySQL singleton connection
│       │   ├── UserDAO.java
│       │   ├── MovieDAO.java
│       │   ├── SeatDAO.java
│       │   └── BookingDAO.java
│       ├── model/
│       │   ├── User.java
│       │   ├── Movie.java
│       │   ├── Seat.java
│       │   └── Booking.java
│       ├── ui/
│       │   ├── LoginScreen.java
│       │   ├── MovieListScreen.java
│       │   ├── SeatSelectionScreen.java
│       │   ├── PaymentScreen.java
│       │   ├── BookingConfirmationScreen.java
│       │   ├── MyBookingsScreen.java
│       │   └── AdminDashboard.java
│       └── util/
│           └── UITheme.java             ← Centralised styling (no CSS files)
├── schema.sql                           ← Run this in MySQL first
├── run.sh                               ← Linux/macOS build & run
├── run.bat                              ← Windows build & run
└── README.md
```

---

## ⚙️ Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| JDK | 21+ | https://adoptium.net |
| JavaFX SDK | 21 | https://gluonhq.com/products/javafx/ |
| MySQL Server | 8.0+ | https://dev.mysql.com/downloads/ |
| MySQL Connector/J | 8.x | https://dev.mysql.com/downloads/connector/j/ |

---

## 🚀 Setup Instructions

### Step 1 – MySQL Database

1. Start MySQL and open a client (MySQL Workbench or CLI).
2. Run the schema file:

```sql
SOURCE /path/to/CinemaBookingSystem/schema.sql;
```

This creates the `cinema_db` database with all tables and seed data.

---

### Step 2 – Configure DB Password

Open `src/cinema/db/DatabaseConnection.java` and set your MySQL root password:

```java
private static final String PASSWORD = "your_mysql_password";
```

---

### Step 3 – Download Dependencies

Create a `lib/` folder inside the project and place the MySQL Connector JAR there:

```
CinemaBookingSystem/
└── lib/
    └── mysql-connector-j-8.3.0.jar
```

Download from: https://dev.mysql.com/downloads/connector/j/

---

### Step 4 – Download JavaFX SDK

Download JavaFX SDK 21 for your OS from:  
https://gluonhq.com/products/javafx/

Extract it. Note the path (e.g. `C:\javafx-sdk-21` or `~/javafx-sdk-21`).

---

### Step 5 – Build and Run

#### Windows:
1. Open `run.bat` and update `JAVAFX_SDK` and `MYSQL_JAR` paths.
2. Double-click `run.bat` or run from Command Prompt:
```bat
run.bat
```

#### Linux / macOS:
1. Open `run.sh` and update `JAVAFX_SDK` and `MYSQL_JAR` paths.
2. Make executable and run:
```bash
chmod +x run.sh
./run.sh
```

---

### Alternative – Manual Compile & Run

```bash
# Compile
javac --module-path ~/javafx-sdk-21/lib \
      --add-modules javafx.controls \
      -cp lib/mysql-connector-j-8.3.0.jar \
      -d out \
      $(find src -name "*.java")

# Run
java --module-path ~/javafx-sdk-21/lib \
     --add-modules javafx.controls \
     -cp "out:lib/mysql-connector-j-8.3.0.jar" \
     cinema.Main
```

---

## 🔐 Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Customer | `john` | `pass123` |

Or register a new customer account via the Register tab.

---

## 🎯 Features

### Customer
- ✅ Register & Login
- ✅ Browse movie cards with genre, language, duration, show time
- ✅ Interactive seat map (green = available, red = booked, blue = selected)
- ✅ Atomic double-booking prevention
- ✅ Payment screen (card / wallet / online banking)
- ✅ Booking confirmation with unique Ticket ID
- ✅ View booking history

### Admin
- ✅ Add / Edit / Delete movies
- ✅ View all bookings system-wide
- ✅ View all registered users

---

## 🏗️ Architecture

- **Pattern:** MVC (Model-View-Controller)
- **OOP:** Encapsulation, Inheritance, Abstraction, Polymorphism
- **Database:** MySQL – normalised to 3NF
- **UI:** JavaFX (pure Java, no FXML/CSS files)
- **Concurrency safety:** `UPDATE … WHERE status='available'` atomic lock prevents double-booking

---

## 🗄️ Database Schema (ERD summary)

```
users (user_id PK, username UNIQUE, email UNIQUE, password, role)
    │
    └──< bookings (booking_id PK, user_id FK, seat_id FK,
                   booking_date, payment_status, ticket_id UNIQUE)
                        │
movies (movie_id PK, ...)
    │
    └──< seats (seat_id PK, movie_id FK, seat_number, status)
                    │
                    └──< bookings.seat_id
```

---

## ⚠️ Troubleshooting

| Problem | Solution |
|---------|----------|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Add MySQL Connector JAR to classpath |
| `Can't connect to MySQL` | Check MySQL is running; verify password in `DatabaseConnection.java` |
| `Module not found: javafx.controls` | Verify `--module-path` points to JavaFX SDK `lib/` folder |
| Seats not showing | Make sure `schema.sql` was executed and seat rows were inserted |
