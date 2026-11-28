# UrbanGlide — Ride Hailing Backend

A ride-hailing backend built with Spring Boot microservices. Covers the full ride lifecycle — user registration, ride booking, driver assignment, and payment — all behind a single API Gateway with JWT auth and Eureka service discovery.

Built as an academic Software Development Project (SDP) at KL University.

---

## Architecture

```
Client (Postman / Swagger)
          |
   API Gateway :8080
          |
  ┌───────┼───────────┐
  |       |           |
User   Ride        Driver   Payment
:8081  :8082        :8083    :8084
  |       |           |        |
  └───────┴───────────┴────────┘
          |
   Eureka Server :8761
          |
   PostgreSQL (local)
   user-db | ride-db | driver-db | payment-db
```

Each service owns its own database. The gateway validates the JWT before routing. Services discover each other through Eureka — no hardcoded URLs.

---

## Services

| Service         | Port | What it does                                          |
|-----------------|------|-------------------------------------------------------|
| eureka-server   | 8761 | Service registry                                      |
| api-gateway     | 8080 | JWT validation + routing to downstream services       |
| user-service    | 8081 | Registration, login, profile management               |
| ride-service    | 8082 | Ride lifecycle, driver assignment, payment triggering |
| driver-service  | 8083 | Driver profiles, status, location, ride history       |
| payment-service | 8084 | Payment processing, refunds, status tracking          |

---

## API Reference

### User Service `/user`
| Method | Endpoint          | Auth | Description              |
|--------|-------------------|------|--------------------------|
| POST   | /user/register    | No   | Create account           |
| POST   | /user/login       | No   | Login, get JWT token     |
| GET    | /user/profile     | Yes  | Get own profile          |
| PUT    | /user/profile     | Yes  | Update own profile       |
| GET    | /user/{userId}    | Yes  | Get user by ID           |
| DELETE | /user/{userId}    | Yes  | Deactivate account       |

### Ride Service `/api/rides`
| Method | Endpoint                         | Auth | Description              |
|--------|----------------------------------|------|--------------------------|
| POST   | /api/rides                       | Yes  | Book a ride              |
| GET    | /api/rides                       | Yes  | List all rides           |
| GET    | /api/rides/{rideId}              | Yes  | Get ride by ID           |
| GET    | /api/rides/user/{userId}         | Yes  | Rides by user            |
| GET    | /api/rides/driver/{driverId}     | Yes  | Rides by driver          |
| PUT    | /api/rides/{rideId}/assign-driver| Yes  | Assign a driver          |
| PUT    | /api/rides/{rideId}/status       | Yes  | Update ride status       |
| PUT    | /api/rides/{rideId}/complete     | Yes  | Complete ride + payment  |
| PUT    | /api/rides/{rideId}/cancel       | Yes  | Cancel ride              |

### Driver Service `/api/drivers`
| Method | Endpoint                          | Auth | Description              |
|--------|-----------------------------------|------|--------------------------|
| POST   | /api/drivers                      | Yes  | Register driver          |
| GET    | /api/drivers                      | Yes  | List all drivers         |
| GET    | /api/drivers/available            | No   | Available drivers        |
| GET    | /api/drivers/nearby               | No   | Drivers near location    |
| GET    | /api/drivers/{driverId}           | Yes  | Get driver by ID         |
| GET    | /api/drivers/{driverId}/rides     | Yes  | Driver ride history      |
| PATCH  | /api/drivers/{driverId}/status    | Yes  | Update status (AVAILABLE/BUSY/OFFLINE) |
| PUT    | /api/drivers/{driverId}/location  | Yes  | Update GPS location      |
| PUT    | /api/drivers/{driverId}/profile   | Yes  | Update profile           |

### Payment Service `/api/payments`
| Method | Endpoint                          | Auth | Description              |
|--------|-----------------------------------|------|--------------------------|
| POST   | /api/payments                     | Yes  | Process payment          |
| GET    | /api/payments/{paymentId}         | Yes  | Get payment by ID        |
| GET    | /api/payments/ride/{rideId}       | Yes  | Payment for a ride       |
| GET    | /api/payments/user/{userId}       | Yes  | Payments by user         |
| GET    | /api/payments/{paymentId}/status  | Yes  | Payment status           |
| POST   | /api/payments/{paymentId}/refund  | Yes  | Initiate refund          |

---

## Tech Stack

- Java 21, Spring Boot 4.0
- Spring Cloud (Eureka, Gateway, OpenFeign, LoadBalancer)
- Spring Security + JWT (HS256)
- Spring Data JPA + Hibernate
- PostgreSQL 17
- Springdoc OpenAPI (Swagger UI)
- JUnit 5 + Mockito (49 unit tests across all services)
- Maven

---

## Running Locally

### Prerequisites
- Java 21
- PostgreSQL 17 running locally
- Databases created: `user-db`, `ride-db`, `driver-db`, `payment-db`

### Start order (each in its own terminal)

```powershell
# 1. Eureka first
cd eureka-server; .\mvnw.cmd spring-boot:run

# 2. Business services (any order)
cd user-service;    .\mvnw.cmd spring-boot:run
cd driver-service;  .\mvnw.cmd spring-boot:run
cd ride-service;    .\mvnw.cmd spring-boot:run
cd payment-service; .\mvnw.cmd spring-boot:run

# 3. Gateway last
cd api-gateway; .\mvnw.cmd spring-boot:run
```

### Verify
- Eureka dashboard: http://localhost:8761
- All requests through gateway: http://localhost:8080
- Swagger UI per service (for direct testing):
  - http://localhost:8081/swagger-ui/index.html
  - http://localhost:8082/swagger-ui/index.html
  - http://localhost:8083/swagger-ui/index.html
  - http://localhost:8084/swagger-ui/index.html

### Running tests

```powershell
# From any service directory
.\mvnw.cmd test
```

49 unit tests total across all services — JUnit 5 + Mockito, no Spring context loaded.

---

## Ride Flow

```
POST /user/register  →  POST /user/login  (get JWT)
         ↓
POST /api/rides  (status: REQUESTED)
         ↓
PUT /api/rides/{id}/assign-driver  (status: ACCEPTED)
         ↓
PUT /api/rides/{id}/status  (status: ONGOING)
         ↓
PUT /api/rides/{id}/complete  →  POST /api/payments  (status: COMPLETED)
```

---

## Database Schema

`spring.jpa.hibernate.ddl-auto=validate` — schema must match entities exactly.

| DB           | Tables   | Key fields                                                      |
|--------------|----------|-----------------------------------------------------------------|
| user-db      | users    | id, fullname, email, password (BCrypt), role, active            |
| ride-db      | rides    | id, user_id, driver_id, pickup, dropoff, status, fare           |
| driver-db    | drivers  | id, name, vehicle_details, status, latitude, longitude, on_ride |
| payment-db   | payments | id, ride_id, user_id, amount, status                            |

---

## Project Status

Under active development as an academic SDP project.
