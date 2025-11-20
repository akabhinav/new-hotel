# Hotel Reservation System

A comprehensive hotel reservation system built with **Java 17** and **Spring Boot 3**, designed to handle hotel bookings with support for high concurrency, dynamic pricing, and overbooking management.

## Table of Contents

- [Features](#features)
- [System Design](#system-design)
- [Architecture](#architecture)
- [Technologies Used](#technologies-used)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Concurrency Handling](#concurrency-handling)
- [Testing](#testing)
- [Configuration](#configuration)

## Features

### Core Functionality
- **Hotel Management**: CRUD operations for hotels and room types
- **Guest Management**: Guest registration and profile management
- **Room Inventory**: Real-time inventory tracking with overbooking support (10%)
- **Reservation System**: Room booking with idempotency and concurrency control
- **Dynamic Pricing**: Date-based pricing management
- **Admin Panel**: Administrative APIs for inventory and rate management

### Technical Features
- **High Concurrency Support**: Optimistic locking with automatic retry mechanism
- **Idempotent APIs**: Prevention of double bookings using reservation IDs
- **Database Constraints**: Multi-layer protection against data inconsistency
- **Caching**: Redis-based caching for improved performance
- **RESTful API**: Well-documented REST APIs with OpenAPI/Swagger
- **Exception Handling**: Comprehensive error handling and validation

## System Design

### Key Design Principles

1. **Microservice-Ready Architecture**: Clear separation of concerns with dedicated services
2. **ACID Compliance**: Leveraging relational database transactions for data integrity
3. **Optimistic Locking**: Preventing race conditions during concurrent reservations
4. **Idempotency**: Using reservation IDs as idempotency keys to prevent duplicate bookings

### Scale Estimates

- **Hotels**: 5,000 hotels
- **Total Rooms**: 1,000,000 rooms
- **Daily Reservations**: ~240,000 (70% occupancy, 3-day average stay)
- **Average TPS**: ~3 reservations per second
- **Peak QPS**: 300+ (for browsing and queries)

## Architecture

### High-Level Components

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       v
┌─────────────────────┐
│   API Gateway       │
└──────┬──────────────┘
       │
       ├─────────────────┐
       │                 │
       v                 v
┌──────────────┐   ┌──────────────┐
│Hotel Service │   │ Reservation  │
│              │   │   Service    │
└──────┬───────┘   └──────┬───────┘
       │                  │
       v                  v
┌──────────────┐   ┌──────────────┐
│  Hotel DB    │   │Reservation DB│
└──────────────┘   └──────────────┘
```

### Layer Architecture

```
┌─────────────────────────────────────┐
│         Controller Layer            │  (REST APIs)
├─────────────────────────────────────┤
│         Service Layer               │  (Business Logic)
├─────────────────────────────────────┤
│         Repository Layer            │  (Data Access)
├─────────────────────────────────────┤
│         Database Layer              │  (MySQL/H2)
└─────────────────────────────────────┘
```

## Technologies Used

- **Java 17**: Latest LTS version of Java
- **Spring Boot 3.2.0**: Application framework
- **Spring Data JPA**: Data persistence
- **MySQL**: Production database (H2 for development)
- **Redis**: Caching layer
- **Lombok**: Boilerplate code reduction
- **SpringDoc OpenAPI**: API documentation
- **Maven**: Build tool
- **Hibernate**: ORM framework

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+ (for production) or H2 (for development)
- Redis 6.0+ (optional, for caching)

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/hotel-reservation-system.git
cd hotel-reservation-system
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run with Development Profile (H2 Database)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on `http://localhost:8080`

### 4. Run with Production Profile (MySQL)

First, ensure MySQL is running and create the database:

```sql
CREATE DATABASE hotel_reservation;
```

Update `application.properties` with your MySQL credentials, then run:

```bash
mvn spring-boot:run
```

### 5. Access the Application

- **API Documentation**: http://localhost:8080/swagger-ui.html
- **H2 Console** (dev mode): http://localhost:8080/h2-console
- **API Endpoints**: http://localhost:8080/api/v1/

## API Documentation

### Main API Endpoints

#### Hotel Management
```
POST   /api/v1/hotels              - Create a new hotel
GET    /api/v1/hotels/{id}         - Get hotel by ID
GET    /api/v1/hotels              - Get all hotels
PUT    /api/v1/hotels/{id}         - Update hotel
DELETE /api/v1/hotels/{id}         - Delete hotel
```

#### Room Types
```
POST   /api/v1/hotels/{hotelId}/room-types              - Create room type
GET    /api/v1/hotels/{hotelId}/room-types              - Get room types
GET    /api/v1/hotels/{hotelId}/room-types/{id}         - Get room type by ID
PUT    /api/v1/hotels/{hotelId}/room-types/{id}         - Update room type
DELETE /api/v1/hotels/{hotelId}/room-types/{id}         - Delete room type
```

#### Reservations
```
POST   /api/v1/reservations/check-availability  - Check room availability
POST   /api/v1/reservations                     - Create reservation
GET    /api/v1/reservations/{id}                - Get reservation by ID
GET    /api/v1/reservations/guest/{guestId}     - Get guest's reservations
DELETE /api/v1/reservations/{id}                - Cancel reservation
PATCH  /api/v1/reservations/{id}/status         - Update reservation status
```

#### Guest Management
```
POST   /api/v1/guests              - Create guest
GET    /api/v1/guests/{id}         - Get guest by ID
GET    /api/v1/guests              - Get all guests
PUT    /api/v1/guests/{id}         - Update guest
DELETE /api/v1/guests/{id}         - Delete guest
```

#### Admin APIs
```
POST   /api/v1/admin/hotels/{hotelId}/room-types/{roomTypeId}/inventory/init  - Initialize inventory
PUT    /api/v1/admin/hotels/{hotelId}/room-types/{roomTypeId}/inventory       - Update inventory
GET    /api/v1/admin/hotels/{hotelId}/room-types/{roomTypeId}/inventory       - Get inventory
POST   /api/v1/admin/hotels/{hotelId}/room-types/{roomTypeId}/rates           - Set rate
POST   /api/v1/admin/hotels/{hotelId}/room-types/{roomTypeId}/rates/bulk      - Set bulk rates
```

### Sample API Requests

#### 1. Create a Hotel
```bash
curl -X POST http://localhost:8080/api/v1/hotels \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Grand Plaza Hotel",
    "address": "123 Main St",
    "location": "New York",
    "description": "Luxury hotel in downtown",
    "phoneNumber": "+1-212-555-0100",
    "email": "info@grandplaza.com",
    "starRating": 5
  }'
```

#### 2. Check Availability
```bash
curl -X POST http://localhost:8080/api/v1/reservations/check-availability \
  -H "Content-Type: application/json" \
  -d '{
    "hotelId": 1,
    "roomTypeId": 1,
    "startDate": "2025-01-01",
    "endDate": "2025-01-05",
    "roomCount": 2
  }'
```

#### 3. Make a Reservation
```bash
curl -X POST http://localhost:8080/api/v1/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "reservationId": "RES-2025-001",
    "hotelId": 1,
    "roomTypeId": 1,
    "guestId": 1,
    "startDate": "2025-01-01",
    "endDate": "2025-01-05",
    "roomCount": 2,
    "specialRequests": "High floor, non-smoking"
  }'
```

## Database Schema

### Core Tables

#### hotel
```sql
- hotel_id (PK)
- name
- address
- location
- description
- phone_number
- email
- star_rating
- created_at
- updated_at
```

#### room_type
```sql
- room_type_id (PK)
- hotel_id (FK)
- name
- description
- max_occupancy
- base_price
- bed_type
- room_size
- has_wifi
- has_breakfast
- is_smoking_allowed
```

#### room
```sql
- room_id (PK)
- hotel_id (FK)
- room_type_id (FK)
- room_number
- floor
- is_available
- notes
```

#### guest
```sql
- guest_id (PK)
- first_name
- last_name
- email (UNIQUE)
- phone_number
- address
- country
- created_at
- updated_at
```

#### reservation
```sql
- reservation_id (PK) -- Used as idempotency key
- hotel_id (FK)
- room_type_id (FK)
- guest_id (FK)
- start_date
- end_date
- room_count
- status (PENDING, PAID, CONFIRMED, CANCELLED, REFUNDED, REJECTED)
- total_price
- special_requests
- version (for optimistic locking)
- created_at
- updated_at
```

#### room_type_inventory
```sql
- hotel_id (PK, FK)
- room_type_id (PK, FK)
- date (PK)
- total_inventory
- total_reserved
- version (for optimistic locking)
```

#### room_type_rate
```sql
- hotel_id (PK, FK)
- room_type_id (PK, FK)
- date (PK)
- rate
- currency
```

## Concurrency Handling

### Double Booking Prevention

The system uses multiple strategies to prevent double bookings:

#### 1. Idempotency Keys
```java
// reservation_id serves as the idempotency key
@Id
@Column(name = "reservation_id")
private String reservationId;
```

If a user clicks "book" multiple times, only the first request succeeds. Subsequent requests with the same `reservation_id` will fail with a `DuplicateReservationException`.

#### 2. Optimistic Locking
```java
@Version
@Column(name = "version")
private Long version;
```

When multiple users try to book the same room simultaneously:
- Each transaction reads the current inventory
- When saving, JPA checks if the version has changed
- If changed, throws `OptimisticLockException`
- Automatic retry mechanism attempts the booking again

#### 3. Database Constraints
```sql
CHECK (total_inventory - total_reserved >= 0)
```

As a final safety net, database constraints ensure inventory never goes negative.

#### 4. Retry Mechanism
```java
@Retryable(
    retryFor = {OptimisticLockException.class},
    maxAttempts = 3,
    backoff = @Backoff(delay = 100, multiplier = 2)
)
```

Failed reservations due to concurrent access are automatically retried with exponential backoff.

### Overbooking Support

The system supports 10% overbooking:

```java
public boolean canReserve(int roomsToReserve) {
    int maxAllowed = (int) Math.floor(totalInventory * 1.1); // 10% overbooking
    return (totalReserved + roomsToReserve) <= maxAllowed;
}
```

## Testing

### Running Tests

```bash
mvn test
```

### Manual Testing with Swagger

1. Start the application
2. Navigate to http://localhost:8080/swagger-ui.html
3. Use the interactive API documentation to test endpoints

### Sample Test Workflow

1. **Create a Hotel** via `POST /api/v1/hotels`
2. **Create a Room Type** via `POST /api/v1/hotels/{hotelId}/room-types`
3. **Create a Guest** via `POST /api/v1/guests`
4. **Initialize Inventory** via `POST /api/v1/admin/.../inventory/init`
5. **Set Rates** via `POST /api/v1/admin/.../rates/bulk`
6. **Check Availability** via `POST /api/v1/reservations/check-availability`
7. **Make a Reservation** via `POST /api/v1/reservations`

## Configuration

### Profiles

- **dev**: Uses H2 in-memory database, simple caching
- **default**: Uses MySQL, Redis caching

### Key Configuration Files

- `application.properties`: Main configuration
- `application-dev.properties`: Development-specific settings

### Environment Variables

You can override properties using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://your-host:3306/hotel_reservation
export SPRING_DATASOURCE_USERNAME=your-username
export SPRING_DATASOURCE_PASSWORD=your-password
export SPRING_DATA_REDIS_HOST=your-redis-host
```

## Project Structure

```
src/
├── main/
│   ├── java/com/hotel/reservation/
│   │   ├── config/           # Configuration classes
│   │   ├── controller/       # REST controllers
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── entity/           # JPA entities
│   │   ├── exception/        # Custom exceptions
│   │   ├── repository/       # Data repositories
│   │   ├── service/          # Business logic
│   │   └── HotelReservationApplication.java
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       └── data.sql          # Sample data
└── test/                     # Test classes
```

## Key Design Decisions

### Why Optimistic Locking?

- **Better Performance**: No database locks held during user think time
- **Higher Throughput**: Suitable for low-to-medium contention scenarios
- **Automatic Retry**: Failed transactions can be retried automatically

### Why Reservation ID as Idempotency Key?

- **Simplicity**: One identifier serves dual purposes
- **Client-Generated**: Client can retry safely with the same ID
- **Database Constraint**: Primary key ensures uniqueness

### Why Room Type Instead of Specific Rooms?

- **Industry Standard**: Hotels assign specific rooms at check-in, not booking
- **Flexibility**: Easier to manage inventory and handle room maintenance
- **Better UX**: Guests book room types (e.g., "King Suite") not specific room numbers

## Performance Considerations

- **Caching**: Hotels and room types are cached (read-heavy data)
- **Batch Processing**: Hibernate batch inserts/updates enabled
- **Connection Pooling**: HikariCP with optimized settings
- **Indexes**: Strategic indexes on frequently queried columns
- **Lazy Loading**: Related entities loaded on-demand

## Future Enhancements

- [ ] Payment gateway integration
- [ ] Email notifications
- [ ] User authentication and authorization (Spring Security)
- [ ] Rate limiting
- [ ] Distributed caching with Redis Cluster
- [ ] Database sharding for horizontal scaling
- [ ] Event-driven architecture with message queues
- [ ] Real-time availability updates with WebSockets
- [ ] Analytics and reporting
- [ ] Multi-currency support

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Contact

For questions or support, please contact: support@hotelreservation.com

---

**Built with ❤️ using Spring Boot**
