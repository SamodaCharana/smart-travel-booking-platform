<<<<<<< HEAD
# Smart Travel Booking Platform - Complete Implementation Guide

## 📋 Project Overview

A distributed microservices-based travel booking platform demonstrating inter-service communication using **Feign Client**, **WebClient**, and **REST APIs**.

### 🏗️ Architecture

```
                           ┌─────────────────┐
                           │  Client/Postman │
                           └────────┬────────┘
                                    │
                                    ▼
                    ┌───────────────────────────────┐
                    │   BOOKING SERVICE (8080)       │
                    │   Main Orchestrator            │
                    └────┬──────┬──────┬──────┬─────┘
                         │      │      │      │
              WebClient  │      │Feign │Feign │  WebClient
                         │      │      │      │
                    ┌────▼──┐ ┌─▼────┐┌▼────┐└──────▼────────┐
                    │ User  │ │Flight││Hotel││  Notification │
                    │ (8081)│ │(8082)││(8083││    (8085)     │
                    └───▲───┘ └──────┘└─────┘└───────────────┘
                        │
                        │ WebClient
                        │
                  ┌─────┴──────┐
                  │  Payment   │
                  │   (8084)   │
                  └────────────┘
```

## 🔧 Technologies Used

- **Java 21**
- **Spring Boot 3.5.7**
- **Spring Cloud OpenFeign 2024.0.0**
- **Spring WebFlux (WebClient)**
- **Spring Data JPA**
- **MySQL Database** (Persistent Storage)
- **Lombok**
- **SpringDoc OpenAPI (Swagger)**
- **Maven**

## 📁 Project Structure

```
smart-travel-platform/
├── user-service/              # Port 8081
│   ├── src/
│   ├── pom.xml
│   └── README.md
├── flight-service/            # Port 8082
│   ├── src/
│   └── pom.xml
├── hotel-service/             # Port 8083
│   ├── src/
│   └── pom.xml
├── payment-service/           # Port 8084
│   ├── src/
│   └── pom.xml
├── notification-service/      # Port 8085
│   ├── src/
│   └── pom.xml
├── booking-service/           # Port 8080 (Main)
│   ├── src/
│   └── pom.xml
├── postman/
│   └── Smart-Travel-Platform.postman_collection.json
└── README.md
```

## 🚀 Setup Instructions

### Prerequisites

1. **Java 17+** installed
2. **Maven 3.8+** installed
3. **MySQL 8.0+** installed and running
4. **Postman** (for testing)
5. **Git** installed

### Step 1: MySQL Database Setup

**Install MySQL** (if not already installed):

```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install mysql-server

# macOS (using Homebrew)
brew install mysql
brew services start mysql

# Windows
# Download from: https://dev.mysql.com/downloads/installer/
```

**Create Databases:**

```sql
# Connect to MySQL
mysql -u root -p

# Create databases for each service
CREATE DATABASE user_service_db;
CREATE DATABASE flight_service_db;
CREATE DATABASE hotel_service_db;
CREATE DATABASE booking_service_db;
CREATE DATABASE payment_service_db;
CREATE DATABASE notification_service_db;

# Create user (recommended for security)
CREATE USER 'travel_user'@'localhost' IDENTIFIED BY 'travel_password';

# Grant privileges
GRANT ALL PRIVILEGES ON user_service_db.* TO 'travel_user'@'localhost';
GRANT ALL PRIVILEGES ON flight_service_db.* TO 'travel_user'@'localhost';
GRANT ALL PRIVILEGES ON hotel_service_db.* TO 'travel_user'@'localhost';
GRANT ALL PRIVILEGES ON booking_service_db.* TO 'travel_user'@'localhost';
GRANT ALL PRIVILEGES ON payment_service_db.* TO 'travel_user'@'localhost';
GRANT ALL PRIVILEGES ON notification_service_db.* TO 'travel_user'@'localhost';

FLUSH PRIVILEGES;
EXIT;
```

### Step 2: Update Maven Dependencies

Add MySQL connector to each service's `pom.xml`:

```xml
<!-- MySQL Driver -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Step 3: Configure application.yml

Update `application.yml` for each service with MySQL configuration:

**Example for User Service (8081):**

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  
  datasource:
    url: jdbc:mysql://localhost:3306/user_service_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: travel_user
    password: travel_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true
```

**Apply similar configuration for other services:**
- Flight Service → `flight_service_db` (Port 8082)
- Hotel Service → `hotel_service_db` (Port 8083)
- Payment Service → `payment_service_db` (Port 8084)
- Notification Service → `notification_service_db` (Port 8085)
- Booking Service → `booking_service_db` (Port 8080)

### Step 4: Clone or Create Project Structure

```bash
mkdir smart-travel-platform
cd smart-travel-platform
mkdir user-service flight-service hotel-service booking-service payment-service notification-service postman
```

For each service, create the following structure:

```
service-name/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/travel/servicename/
│       │       ├── ServiceNameApplication.java
│       │       ├── entity/
│       │       ├── dto/
│       │       ├── repository/
│       │       ├── service/
│       │       ├── controller/
│       │       ├── exception/
│       │       ├── config/ (for WebClient/Feign)
│       │       └── client/ (for Feign clients)
│       └── resources/
│           └── application.yml
└── pom.xml
```

### Step 5: Build Each Service

Navigate to each service folder and run:

```bash
cd user-service
mvn clean install
```

Repeat for all services.

### Step 6: Start Services (IMPORTANT ORDER)

Start services in the following order:

1. **User Service** (8081)
   ```bash
   cd user-service
   mvn spring-boot:run
   ```

2. **Flight Service** (8082)
   ```bash
   cd flight-service
   mvn spring-boot:run
   ```

3. **Hotel Service** (8083)
   ```bash
   cd hotel-service
   mvn spring-boot:run
   ```

4. **Notification Service** (8085)
   ```bash
   cd notification-service
   mvn spring-boot:run
   ```

5. **Payment Service** (8084)
   ```bash
   cd payment-service
   mvn spring-boot:run
   ```

6. **Booking Service** (8080) - START LAST
   ```bash
   cd booking-service
   mvn spring-boot:run
   ```

### Step 7: Verify All Services are Running

Check each service's health:

- User: http://localhost:8081/api/users
- Flight: http://localhost:8082/api/flights
- Hotel: http://localhost:8083/api/hotels
- Payment: http://localhost:8084/api/payments
- Notification: http://localhost:8085/api/notifications
- Booking: http://localhost:8080/api/bookings

### Step 8: Verify Database Tables

Tables will be created automatically by Hibernate. Verify in MySQL:

```sql
# Connect to MySQL
mysql -u travel_user -p

# Check tables
USE user_service_db;
SHOW TABLES;

USE flight_service_db;
SHOW TABLES;

# ... check other databases
```

## 🧪 Testing with Postman

### Import Postman Collection

1. Open Postman
2. Click **Import**
3. Select `Smart-Travel-Platform.postman_collection.json`

### Execute Test Flow

**Step 1: Create User**
```
POST http://localhost:8081/api/users
{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "+94771234567"
}
```
Response: Note the `id` (e.g., 1)

**Step 2: Create Flight**
```
POST http://localhost:8082/api/flights
{
  "flightNumber": "UL123",
  "airline": "SriLankan Airlines",
  "origin": "Colombo",
  "destination": "Dubai",
  "departureTime": "2025-01-10T08:00:00",
  "arrivalTime": "2025-01-10T12:30:00",
  "price": 750.00,
  "availableSeats": 50
}
```
Response: Note the `id` (e.g., 1)

**Step 3: Create Hotel**
```
POST http://localhost:8083/api/hotels
{
  "name": "Grand Hyatt",
  "location": "Dubai",
  "address": "Sheikh Zayed Road, Dubai",
  "starRating": 5,
  "pricePerNight": 250.00,
  "availableRooms": 30
}
```
Response: Note the `id` (e.g., 1)

**Step 4: Create Booking (MAIN FLOW)**
```
POST http://localhost:8080/api/bookings
{
  "userId": 1,
  "flightId": 1,
  "hotelId": 1,
  "travelDate": "2025-01-10"
}
```

This triggers the complete flow:
1. ✅ Validates user via **WebClient**
2. ✅ Checks flight availability via **Feign Client**
3. ✅ Checks hotel availability via **Feign Client**
4. ✅ Calculates total cost
5. ✅ Creates booking (PENDING)
6. ✅ Reserves flight and hotel
7. ✅ Initiates payment via **WebClient**
8. ✅ Sends notification via **WebClient**
9. ✅ Payment service confirms booking via **WebClient**
10. ✅ Updates booking to CONFIRMED

**Step 5: Verify Booking**
```
GET http://localhost:8080/api/bookings/1
```

**Step 6: Check Notifications**
```
GET http://localhost:8085/api/notifications/1
```

## 📊 Communication Details

### Feign Client Usage

**Booking Service → Flight Service**
```java
@FeignClient(name = "flight-service", url = "${services.flight.url}")
public interface FlightClient {
    @GetMapping("/api/flights/{id}/availability")
    AvailabilityResponse checkAvailability(@PathVariable Long id);
}
```

**Booking Service → Hotel Service**
```java
@FeignClient(name = "hotel-service", url = "${services.hotel.url}")
public interface HotelClient {
    @GetMapping("/api/hotels/{id}/availability")
    AvailabilityResponse checkAvailability(@PathVariable Long id);
}
```

### WebClient Usage

**Booking Service → User Service**
```java
userWebClient.get()
    .uri("/api/users/validate/{id}", userId)
    .retrieve()
    .bodyToMono(ValidationResponse.class)
    .block();
```

**Booking Service → Notification Service**
```java
notificationWebClient.post()
    .uri("/api/notifications/send")
    .bodyValue(notificationRequest)
    .retrieve()
    .bodyToMono(String.class)
    .block();
```

**Payment Service → Booking Service**
```java
bookingWebClient.put()
    .uri("/api/bookings/{id}/confirm", bookingId)
    .bodyValue(confirmRequest)
    .retrieve()
    .bodyToMono(String.class)
    .block();
```

## 🎯 Key Features Implemented

✅ 6 independent microservices
✅ Feign Client for Flight and Hotel communication
✅ WebClient for User, Notification, and Payment communication
✅ Complete booking orchestration flow
✅ MySQL persistent database storage
✅ Error handling and exception management
✅ DTO pattern for data transfer
✅ Repository pattern with JPA
✅ Swagger documentation (optional)
✅ Transaction management
✅ Logging throughout the flow

## 🗄️ Database Features

### Advantages of MySQL over H2:
- ✅ **Persistent Storage**: Data survives application restarts
- ✅ **Production Ready**: Used in real-world applications
- ✅ **Better Performance**: Optimized for concurrent access
- ✅ **Data Integrity**: ACID compliance
- ✅ **Scalability**: Handles large datasets
- ✅ **Backup & Recovery**: Easy data backup options

### Database Schema:
Each service maintains its own database following the **Database per Service** pattern:

- `user_service_db`: Users table
- `flight_service_db`: Flights table
- `hotel_service_db`: Hotels table
- `booking_service_db`: Bookings table
- `payment_service_db`: Payments table
- `notification_service_db`: Notifications table

## 🐛 Troubleshooting

### MySQL Connection Issues
```bash
# Check MySQL is running
sudo systemctl status mysql    # Linux
brew services list             # macOS

# Test connection
mysql -u travel_user -p

# Check port
netstat -an | grep 3306
```

### Database Not Created
```sql
# Verify databases exist
SHOW DATABASES;

# Verify user privileges
SHOW GRANTS FOR 'travel_user'@'localhost';
```

### Service Won't Start
- Check if MySQL is running
- Verify database credentials in application.yml
- Check if port is already in use
- Verify Java 17+ is installed
- Check Maven dependencies

### Feign Client Error
- Ensure target services are running first
- Check service URLs in application.yml
- Verify port numbers

### WebClient Timeout
- Increase timeout in WebClient configuration
- Check if target service is responding

### JPA/Hibernate Errors
- Check entity relationships
- Verify MySQL dialect is set correctly
- Ensure `ddl-auto` is set to `update` or `create`
- Check for SQL syntax errors in logs

## 📸 Expected Output

When you create a booking, you should see logs like:

```
INFO: Starting booking process for user: 1
INFO: User validation successful
INFO: Flight available: 1
INFO: Hotel available: 1
INFO: Total cost calculated: 1000.0
INFO: Booking created with ID: 1
INFO: Flight and hotel reserved successfully
INFO: Payment initiated for booking: 1
INFO: Notification sent to user: 1
INFO: Booking 1 confirmed with status: CONFIRMED
```

**MySQL Database Verification:**
```sql
# Check booking record
USE booking_service_db;
SELECT * FROM bookings;

# Check payment record
USE payment_service_db;
SELECT * FROM payments;

# Check notification record
USE notification_service_db;
SELECT * FROM notifications;
```



## 📊 Database Queries for Verification

```sql
-- Check all bookings
USE booking_service_db;
SELECT b.id, b.user_id, b.flight_id, b.hotel_id, 
       b.status, b.total_cost, b.travel_date 
FROM bookings b;

-- Check user details
USE user_service_db;
SELECT * FROM users;

-- Check flight bookings
USE flight_service_db;
SELECT * FROM flights;

-- Check hotel bookings
USE hotel_service_db;
SELECT * FROM hotels;

-- Check payment status
USE payment_service_db;
SELECT p.id, p.booking_id, p.amount, 
       p.status, p.payment_date 
FROM payments p;

-- Check notifications sent
USE notification_service_db;
SELECT n.id, n.user_id, n.message, 
       n.type, n.sent_at 
FROM notifications n;
```

## 📞 Support

For issues or questions:
- Check service logs
- Verify MySQL is running
- Verify database connections
- Test individual services before booking flow
- Review Postman collection
- Check MySQL error logs: `/var/log/mysql/error.log`

---

**Author**: Samoda Charana Ediriweera <br>
**University**: University of Sri Jayewardenepura <br>
**Index No**: ICT/21/836 <br>
=======
# smart-travel-booking-platform
Smart Travel Booking Platform – A distributed microservices-based travel booking system demonstrating inter-service communication using Spring Boot, Feign Client, WebClient, and REST APIs.
>>>>>>> 3cea11c3c6e54d6a2820c1968f334a2893ef537d
