
# ⚙️ Microservices Energy Monitoring Platform

A distributed microservices platform for managing users, devices, and energy consumption monitoring, using Spring Boot, RabbitMQ, and PostgreSQL.

---

## 📚 Table of Contents

1. [Microservices Overview](#microservices-overview)
2. [Inter-service Communication](#inter-service-communication)
3. [Docker Setup](#docker-setup)
4. [API Gateway (Traefik)](#api-gateway-traefik)
5. [Databases](#databases)
6. [Python Synthetic Generator](#python-synthetic-generator)
7. [Postman Collections](#postman-collections)
8. [Manual Testing Flow](#manual-testing-flow)
9. [Monitoring Result Example](#monitoring-result-example)
10. [Development Mode](#development-mode)
11. [Technologies Used](#technologies-used)
12. [Project structure](#project-structure)
---

## 🧩 Microservices Overview

### 2.1 Authentication Service

**Responsibilities:**
- User login and registration
- JWT generation
- User validation
- Publishes RabbitMQ events: `USER_CREATED`, `USER_UPDATED`, `USER_DELETED`

**Tech Stack:**
- Spring Security (JWT)
- PostgreSQL (`db-auth`)
- RabbitMQ Sync Exchange
- Spring AMQP

---

### 2.2 User Service

**Responsibilities:**
- CRUD for users
- User-device mapping
- Consumes events from Authentication
- Publishes events to Device & Monitoring services

**Components:**
- `UserSyncListener`
- `SyncPublisher`

---

### 2.3 Device Service

**Responsibilities:**
- CRUD for devices
- Device-user assignments
- Publishes events: `DEVICE_CREATED`, `UPDATED`, `DELETED`
- Consumes mapping events

**Components:**
- `SyncConsumer`
- `SyncPublisher`

---

### 2.4 Monitoring Service

**Responsibilities:**
- Process measurements
- Aggregate hourly consumption
- Exposes endpoints:

```
GET /monitoring/users/{userId}/daily?day=YYYY-MM-DD
```

**Queues Consumed:**
- `sync-queue-monitoring` (user/device/mapping)
- `monitoring-measurements-queue` (live measurements → `HourlyConsumption`)

**Aggregation Logic:**
```sql
ON CONFLICT (device_id, hour_start)
DO UPDATE SET value_kwh = value_kwh + EXCLUDED.value_kwh
```

---

##  Inter-service Communication

### 3.1 Sync Events (Fanout Exchange)

**Exchange:** `sync-exchange` (type: FANOUT)  
**Queues:**
- `sync-queue-auth`
- `sync-queue-user`
- `sync-queue-device`
- `sync-queue-monitoring`

**Event Structure (SyncEvent):**
```json
{
  "entity": "USER | DEVICE | DEVICE_USER_MAPPING",
  "action": "CREATED | UPDATED | DELETED | MAPPED | UNMAPPED",
  "data": { ... }
}
```

---

### 3.2 Monitoring Measurements Queue

- Queue: `monitoring-measurements-queue`
- Producer: Python test data generator
- Consumer: `Monitoring → MeasurementConsumer → repo.upsertAdd()`

---

##  Docker Setup

### Services

- Traefik Gateway (port `80`, dashboard `8080`)
- RabbitMQ (port `5672`, UI `15672`)
- PostgreSQL ×4 (ports `5433–5436`)
- Spring Boot microservices:
  - `spring-auth`
  - `spring-user`
  - `spring-device`
  - `spring-monitoring`
- React frontend container

### Commands

```bash
# Start all containers
docker compose up --build

# Stop containers
docker compose down

# Rebuild one microservice
docker compose build --no-cache spring-monitoring
```

---

## 🌐 API Gateway (Traefik)

**Route mapping:**

| Microservice     | Path Prefix     | Port |
|------------------|------------------|------|
| Authentication   | `/auth`          | 8082 |
| User             | `/users`         | 8080 |
| Device           | `/devices`       | 8081 |
| Monitoring       | `/monitoring`    | 8083 |
| Frontend         | `/`              | 80   |

**Examples:**

```http
http://localhost/auth/...
http://localhost/users/...
http://localhost/devices/...
http://localhost/monitoring/...
```

---

## 🗄 Databases

| Microservice  | DB Name      | Port |
|---------------|--------------|------|
| auth          | `auth`       | 5435 |
| user          | `user`       | 5433 |
| device        | `device`     | 5434 |
| monitoring    | `monitoring` | 5436 |

**All use:**
- User: `postgres`
- Password: `password`

---

## 📡 Python Synthetic Generator

A Python script simulating energy measurements.

### Features:
- Supports historical and live generation
- 6 measurements per hour (every 10 minutes)
- Sends to: `monitoring-measurements-queue`

### Run:

```bash
python generator.py
```

---
##  Postman Collections

Use these collections for testing each microservice:

- `postman_auth.json`
- `postman_user.json`
- `postman_device.json`
- `postman_monitoring.json`

---

## Manual Testing Flow

1. **Register User**  
   `POST /auth/register`

2. **Login → Get JWT Token**

3. **Create Device**  
   `POST /devices`

4. **Map User to Device**  
   `POST /devices/{deviceId}/assign/{userId}`

5. **Run Python Generator**  
   ✔ Measurements are sent to RabbitMQ  
   ✔ Monitoring service aggregates data

6. **Check Daily Consumption**  
   `GET /monitoring/users/{userId}/daily?day=YYYY-MM-DD`

---

##  Monitoring Result Example

```json
[
  { "hour": 0, "valueKwh": 1.33 },
  { "hour": 1, "valueKwh": 0.55 },
  ...
  { "hour": 23, "valueKwh": 2.91 }
]
```

---

## 🛠 Development Mode

To run a single service manually (e.g. Monitoring):

```bash
cd monitoring
./mvnw spring-boot:run
```

---

##  Technologies Used

### Backend
- Java 23
- Spring Boot 3.3
- Spring Security + JWT
- Spring Data JPA + Hibernate
- Spring AMQP (RabbitMQ)
- PostgreSQL

### Infrastructure
- Docker Compose
- Traefik Gateway
- RabbitMQ
- Multi-module Microservices Architecture

### Frontend
- React (containerized)


---

## Project structure
```
demo/
├── .mvn
│   └── wrapper
│       └── maven-wrapper.properties
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── demo
│   │   │               ├── controllers
│   │   │               │   └── PersonController.java
│   │   │               ├── dtos
│   │   │               │   ├── builders
│   │   │               │   │   └── PersonBuilder.java
│   │   │               │   ├── validators
│   │   │               │   │   ├── annotation
│   │   │               │   │   │   └── AgeLimit.java
│   │   │               │   │   └── AgeValidator.java
│   │   │               │   ├── PersonDetailsDTO.java
│   │   │               │   └── PersonDTO.java
│   │   │               ├── entities
│   │   │               │   └── Person.java
│   │   │               ├── handlers
│   │   │               │   ├── exceptions
│   │   │               │   │   └── model
│   │   │               │   │       ├── CustomException.java
│   │   │               │   │       ├── ExceptionHandlerResponseDTO.java
│   │   │               │   │       └── ResourceNotFoundException.java
│   │   │               │   └── RestExceptionHandler.java
│   │   │               ├── repositories
│   │   │               │   └── PersonRepository.java
│   │   │               ├── services
│   │   │               │   └── PersonService.java
│   │   │               └── DemoApplication.java
│   │   └── resources
│   │       ├── static
│   │       ├── templates
│   │       └── application.properties
│   └── test
│       └── java
│           └── com
│               └── example
│                   └── demo
│                       └── DemoApplicationTests.java
├── .gitattributes
├── .gitignore
├── HELP.md
├── mvnw
├── mvnw.cmd
├── pom.xml
└── postman_collection.json
```

```

device/
├── .idea/
├── .mvn/
│   └── wrapper/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/demo/
│       │       ├── config/
│       │       │   ├── RabbitConfig.java
│       │       │   └── SecurityConfig.java
│       │       ├── controllers/
│       │       │   ├── DeviceController.java
│       │       │   └── UserController.java
│       │       ├── dtos/
│       │       │   ├── builders/
│       │       │   │   ├── DeviceBuilder.java
│       │       │   │   └── UserBuilder.java
│       │       │   ├── validators/
│       │       │   │   └── annotation/
│       │       │   ├── DeviceDetailsDTO.java
│       │       │   ├── DeviceDTO.java
│       │       │   ├── DeviceUserMappingDTO.java
│       │       │   ├── SyncEvent.java
│       │       │   ├── UserDetailsDTO.java
│       │       │   └── UserDTO.java
│       │       ├── entities/
│       │       │   ├── Device.java
│       │       │   ├── DeviceUserMapping.java
│       │       │   └── User.java
│       │       ├── handlers/
│       │       │   └── exceptions/model/
│       │       │       ├── CustomException.java
│       │       │       ├── ExceptionHandlerResponseDTO.java
│       │       │       └── ResourceNotFoundException.java
│       │       │   └── RestExceptionHandler.java
│       │       ├── repositories/
│       │       │   ├── DeviceRepository.java
│       │       │   ├── DeviceUserMappingRepository.java
│       │       │   └── UserRepository.java
│       │       ├── security/
│       │       │   ├── JwtAuthenticationFilter.java
│       │       │   └── JwtUtils.java
│       │       ├── services/
│       │       │   ├── DeviceService.java
│       │       │   ├── SyncConsumer.java
│       │       │   ├── SyncPublisher.java
│       │       │   └── UserService.java
│       │       └── DemoApplication.java
│       └── resources/
│           └── application.properties
├── test/
├── target/
├── Dockerfile
├── .gitignore
├── .gitattributes
└── pom.xml
```

```

authentication/
├── .idea/
├── .mvn/
│   └── wrapper/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/authentication/
│       │       ├── config/
│       │       │   └── RabbitConfig.java
│       │       ├── controller/
│       │       │   └── AuthController.java
│       │       ├── dto/
│       │       │   ├── AuthRequest.java
│       │       │   ├── RegisterDTO.java
│       │       │   └── UserDTO.java
│       │       ├── entities/
│       │       │   ├── Role.java
│       │       │   ├── SyncEvent.java
│       │       │   └── User.java
│       │       ├── repository/
│       │       │   └── UserRepository.java
│       │       ├── security/
│       │       │   ├── CustomUserDetails.java
│       │       │   ├── CustomUserDetailsService.java
│       │       │   ├── JwtUtils.java
│       │       │   └── SecurityConfig.java
│       │       ├── service/
│       │       │   ├── AuthService.java
│       │       │   └── SyncPublisher.java
│       │       └── AuthenticationApplication.java
│       └── resources/
│           ├── static/
│           ├── templates/
│           └── application.properties
├── test/
├── target/
├── Dockerfile
├── HELP.md
├── pom.xml
├── mvnw
├── mvnw.cmd
└── postman_auth.json

```

```

user/
├── .idea/
├── .mvn/
│   └── wrapper/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/demo/
│       │       ├── config/
│       │       │   ├── RabbitConfig.java
│       │       │   └── SecurityConfig.java
│       │       ├── controllers/
│       │       │   └── UserController.java
│       │       ├── dtos/
│       │       │   ├── builders/
│       │       │   │   └── UserBuilder.java
│       │       │   ├── validators/
│       │       │   │   └── annotation/
│       │       │   ├── AgeValidator.java
│       │       │   ├── SyncEvent.java
│       │       │   ├── UserDetailsDTO.java
│       │       │   └── UserDTO.java
│       │       ├── entities/
│       │       │   └── User.java
│       │       ├── handlers/
│       │       │   └── exceptions/model/
│       │       │       ├── CustomException.java
│       │       │       ├── ExceptionHandlerResponseDTO.java
│       │       │       └── ResourceNotFoundException.java
│       │       │   └── RestExceptionHandler.java
│       │       ├── repositories/
│       │       │   └── UserRepository.java
│       │       ├── security/
│       │       │   ├── JwtAuthenticationFilter.java
│       │       │   └── JwtUtils.java
│       │       ├── services/
│       │       │   ├── SyncPublisher.java
│       │       │   ├── UserService.java
│       │       │   └── UserSyncListener.java
│       │       └── DemoApplication.java
│       └── resources/
│           └── application.properties
├── test/
├── target/
├── Dockerfile
├── .gitignore
├── .gitattributes
└── pom.xml
```

```

monitoring/
├── .idea/
├── .mvn/
│   └── wrapper/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/demo/
│       │       ├── config/
│       │       │   └── RabbitConfig.java
│       │       ├── controllers/
│       │       │   └── MonitoringController.java
│       │       ├── dtos/
│       │       │   ├── ConsumptionPointDTO.java
│       │       │   ├── MeasurementMessage.java
│       │       │   └── SyncEvent.java
│       │       ├── entities/
│       │       │   ├── Device.java
│       │       │   ├── DeviceUserMapping.java
│       │       │   ├── HourlyConsumption.java
│       │       │   ├── HourlyConsumptionId.java
│       │       │   └── User.java
│       │       ├── listeners/
│       │       │   ├── MeasurementConsumer.java
│       │       │   └── SyncConsumer.java
│       │       ├── repositories/
│       │       │   ├── DeviceRepository.java
│       │       │   ├── DeviceUserMappingRepository.java
│       │       │   ├── HourlyConsumptionRepository.java
│       │       │   └── UserRepository.java
│       │       ├── services/
│       │       │   └── MonitoringService.java
│       │       └── DemoApplication.java
│       └── resources/
│           └── application.properties
├── test/
├── target/
├── Dockerfile
├── .gitignore
├── .gitattributes
└── pom.xml
```
