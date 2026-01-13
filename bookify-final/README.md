# Bookify 

##  Project Overview

Bookify is a complete booking management system featuring:
- **Web Frontend** 
- **Java Backend** with multi-threaded server
- **PostgreSQL Database** with role-based access
- **38 Unit Tests** covering all models
- **Socket + HTTP** dual-protocol support

---


##  Architecture

```
┌──────────────────────┐
│   Web Frontend       │
│   (HTML/CSS/JS)      │
│                      │
│  - index.html        │
│  - login.html        │
│  - signup.html       │
│  - dashboard pages   │
└──────────┬───────────┘
           │
           │ HTTP (Port 8080)
           │
┌──────────▼───────────┐         ┌─────────────────┐
│  Java Backend        │         │  PostgreSQL DB  │
│  BookifyServer.java  │◄───────►│                 │
│                      │  JDBC   │  - users        │
│  - HTTP API (8080)   │         │  - services     │
│  - Socket (8081)     │         │  - appointments │
│  - Multi-threaded    │         └─────────────────┘
└──────────────────────┘
```

---

##  Project Structure

```
bookify-final/
├── web/                              # Web frontend
│   ├── index.html                    # Landing page (Scene 1)
│   ├── login.html                    # Login (Scene 2)
│   ├── signup.html                   # Registration (Scene 3)
│   ├── login.js, signup.js           # Frontend logic
│   └── *.css                         # Styles
│
├── src/main/java/ro/bookify/
│   ├── model/                        # Domain models (validated)
│   │   ├── User.java                 # BCrypt hashing, validation
│   │   ├── Service.java              # Price/duration validation
│   │   ├── Appointment.java          # Date/status validation
│   │   └── Role.java                 # ADMIN, STAFF, CLIENT
│   │
│   ├── database/                     # Data Access Layer
│   │   ├── DatabaseManager.java      # DB connection & setup
│   │   ├── UserDAO.java              # User CRUD operations
│   │   ├── ServiceDAO.java           # Service CRUD operations
│   │   └── AppointmentDAO.java       # Appointment CRUD operations
│   │
│   └── server/                       # Server implementation
│       └── BookifyServer.java        # HTTP + Socket server
│
├── src/test/java/ro/bookify/model/  # Unit tests (48 tests)
│   ├── UserTest.java
│   ├── ServiceTest.java
│   └── AppointmentTest.java
│
├── pom.xml                           # Maven dependencies
├── database_setup.sql                # Database schema
└── README.md                         # This file
```

---

##  Quick Start

### 1. Database Setup (2 minutes)

```bash
# Create database
sudo -u postgres psql
CREATE DATABASE bookify;
CREATE USER bookify_admin WITH PASSWORD 'bookify123';
GRANT ALL PRIVILEGES ON DATABASE bookify TO bookify_admin;
\q

# Run setup script
sudo -u postgres psql -d bookify -f database_setup.sql
```

### 2. Build Project (1 minute)

```bash
cd bookify-final
mvn clean install
```

### 3. Start Server (30 seconds)

```bash
mvn exec:java -Dexec.mainClass="ro.bookify.server.BookifyServer"
```

You should see:
```
✓ Database initialized
✓ Socket server started on port 8081
✓ HTTP server started on port 8080

🚀 Bookify Server is running!
📱 Web: http://localhost:8080
🔌 Socket: localhost:8081
```

### 4. Access Web Interface

Open browser: **http://localhost:8080**

---

##  Testing

### Run All Unit Tests
```bash
mvn test
```

Expected output: **All 48 tests passed**

### Test Multi-threading
1. Open multiple browser tabs
2. Login from each tab simultaneously  
3. Server handles all connections concurrently

### Test Socket Communication
```bash
# In another terminal
telnet localhost 8081

# Send commands:
LIST_SERVICES
```

---

##  Demo Accounts

The system creates default users on first run:

```
Admin:  admin@bookify.ro  / password123
Staff:  staff@bookify.ro  / password123  
Client: client@bookify.ro / password123
```

---

##  Web Frontend Integration

Your existing web files work with the backend via HTTP API:

### API Endpoints Used:

**POST /api/login**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
→ Response: {"success": true, "userId": 1, "role": "CLIENT"}
```

**POST /api/register**
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123"
}
→ Response: {"success": true, "userId": 5}
```

**GET /api/services**
```json
→ Response: [
  {"id": 1, "name": "Haircut", "durationMinutes": 30, "price": 50.0},
  ...
]
```

**POST /api/appointments**
```json
{
  "userId": 1,
  "serviceId": 2,
  "dateTime": "2025-01-15T14:00"
}
→ Response: {"success": true, "appointmentId": 10}
```

---

##  Database Schema

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) CHECK (role IN ('ADMIN', 'STAFF', 'CLIENT'))
);

CREATE TABLE services (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    duration_minutes INT CHECK (duration_minutes > 0),
    price DECIMAL(10, 2) CHECK (price > 0)
);

CREATE TABLE appointments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    service_id BIGINT REFERENCES services(id),
    date_time TIMESTAMP NOT NULL,
    status VARCHAR(20) CHECK (status IN ('CREATED', 'CONFIRMED', 'DONE', 'CANCELLED'))
);
```

---

##  Security Features

-  BCrypt password hashing
-  SQL injection prevention (PreparedStatements)
-  Input validation on all fields
-  Role-based access control
-  CORS enabled for web frontend

---

##  Key Design Patterns

1. **DAO Pattern** - Separation of data access logic
2. **Multi-threading** - Concurrent client handling
3. **MVC** - Model-View separation
4. **Validation** - Input validation throughout
5. **Dual Protocol** - HTTP + Socket support

---

