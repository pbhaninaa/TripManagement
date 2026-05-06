# TripsManagement System - Complete Architecture Documentation

## 1. SYSTEM OVERVIEW

**TripsManagement** is a production-ready, multi-tenant SaaS platform for managing trip loans/financing with:
- Multi-tenant architecture with complete data isolation
- JWT-based authentication & role-based access control (RBAC)
- WhatsApp notifications via Twilio
- Comprehensive audit logging
- RESTful APIs with Swagger documentation
- Async processing with retry mechanisms

**Tech Stack:**
- Java 21
- Spring Boot 4.0.6
- Spring Security (JWT)
- Spring Data JPA (Hibernate)
- MySQL Database
- Twilio WhatsApp API
- Swagger/OpenAPI 3.0

---

## 2. ARCHITECTURE PATTERN

### Clean Architecture / Layered Architecture

```
┌─────────────────────────────────────────────────┐
│          Presentation Layer (REST APIs)          │
│  - Controllers                                   │
│  - DTOs (Request/Response)                       │
│  - Exception Handlers                            │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│          Service Layer (Business Logic)          │
│  - Services                                      │
│  - Business Rules                                │
│  - Transaction Management                        │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│       Repository Layer (Data Access)             │
│  - JPA Repositories                              │
│  - Query Methods                                 │
└──────────────────┬──────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────┐
│          Database Layer (MySQL)                  │
│  - Entities                                      │
│  - Relationships                                 │
└──────────────────────────────────────────────────┘
```

---

## 3. MULTI-TENANT DESIGN

### Tenant Isolation Strategy

**Discriminator Column Pattern** - Each table has `tenant_id` column

**Implementation:**
1. `TenantContextManager` - Thread-local storage for tenant context
2. `JwtAuthenticationFilter` - Extracts tenant from JWT and sets context
3. All queries automatically filter by `tenant_id`

**Security Features:**
- JWT contains `tenant_id` claim
- All service methods check tenant context
- Repository methods include `tenant_id` in queries
- Prevents cross-tenant data access

---

## 4. MODULE BREAKDOWN

### 4.1 AUTH MODULE

**Components:**
- `AuthController` - Login/Register endpoints
- `UserService` - Authentication logic
- `JwtService` - Token generation/validation
- `SecurityConfiguration` - Security rules
- `JwtAuthenticationFilter` - Request authentication

**Features:**
- JWT token-based authentication
- BCrypt password hashing
- Token expiration (24 hours default)
- Role-based access control

**Endpoints:**
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### 4.2 TRIPS MODULE

**Components:**
- `TripController` - REST endpoints
- `TripService` - Business logic
- `TripRepository` - Data access
- `TripEntity` - JPA entity

**Features:**
- Create trip loan applications
- Approve/reject trips (MANAGER/ADMIN only)
- Track trip status (PENDING, APPROVED, ACTIVE, COMPLETED, CANCELLED)
- Calculate total amount with interest
- Assign users to trips

**Endpoints:**
- `POST /api/trips` - Create trip
- `GET /api/trips` - List all trips (paginated)
- `GET /api/trips/{id}` - Get trip details
- `GET /api/trips/status/{status}` - Filter by status
- `PUT /api/trips/{id}/approve` - Approve trip
- `PUT /api/trips/{id}/reject` - Reject trip
- `POST /api/trips/{tripId}/assign/{userId}` - Assign user

### 4.3 CUSTOMER MODULE

**Components:**
- `CustomerController` - REST endpoints
- `CustomerService` - Business logic
- `CustomerRepository` - Data access
- `CustomerEntity` - JPA entity

**Features:**
- CRUD operations for customers
- Multi-tenant customer isolation
- WhatsApp number storage
- Active/inactive status

**Endpoints:**
- `POST /api/customers` - Create customer
- `GET /api/customers` - List customers (paginated)
- `GET /api/customers/{id}` - Get customer details
- `PUT /api/customers/{id}` - Update customer
- `DELETE /api/customers/{id}` - Deactivate customer

### 4.4 NOTIFICATION MODULE

**Components:**
- `NotificationController` - REST endpoints
- `NotificationService` - Async messaging logic
- `TwilioWhatsAppMessagingService` - Twilio integration
- `NotificationLogEntity` - Message logs

**Features:**
- **Async Processing** - `@Async` for non-blocking sends
- **Retry Mechanism** - Auto-retry failed messages (3 attempts, exponential backoff)
- **Message Templates** - Trip approval, payment reminders
- **Status Tracking** - PENDING, SENDING, SENT, FAILED
- **Audit Trail** - Complete message logs

**Endpoints:**
- `POST /api/notifications/whatsapp` - Send WhatsApp message
- `GET /api/notifications/{id}` - Get notification log

**Twilio Configuration:**
```properties
twilio.accountSid=YOUR_ACCOUNT_SID
twilio.authToken=YOUR_AUTH_TOKEN
twilio.whatsappNumber=whatsapp:+14155238886
```

### 4.5 AUDIT LOGGING MODULE

**Components:**
- `AuditService` - Logging logic
- `AuditLogRepository` - Data access
- `AuditLog` - Entity

**Features:**
- Track all user actions
- Stores: userId, action, entityType, details, timestamp, tenantId
- Indexed for fast queries
- Queryable by user, entity type, or date range

**Usage:**
```java
auditService.logAction(userId, "TRIP_CREATED", "TRIP", "Trip ID: 123");
```

### 4.6 ROLE-BASED ACCESS CONTROL

**Roles:**
- `ADMIN` - Full system access
- `MANAGER` - Approve trips, manage customers
- `AGENT` - Create trips, view data
- `CLIENT` - View own trips only

**Implementation:**
```java
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public TripResponseDto approveTrip(Long tripId) { ... }
```

---

## 5. DATABASE SCHEMA

### Complete MySQL Schema

```sql
-- TENANTS TABLE
CREATE TABLE tenants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    contact_email VARCHAR(255),
    contact_phone VARCHAR(30),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ROLES TABLE
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Insert default roles
INSERT INTO roles (name, description) VALUES
('ADMIN', 'Full system administrator'),
('MANAGER', 'Trip approval and management'),
('AGENT', 'Create trips and customers'),
('CLIENT', 'View own trips');

-- USERS TABLE
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(30),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    INDEX idx_users_tenant (tenant_id),
    INDEX idx_users_username (username),
    INDEX idx_users_email (email)
);

-- USER_ROLES TABLE
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- CUSTOMERS TABLE
CREATE TABLE customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(150),
    phone_number VARCHAR(30),
    whatsapp_number VARCHAR(30),
    address VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    INDEX idx_customers_tenant (tenant_id),
    INDEX idx_customers_email (email)
);

-- TRIPS TABLE
CREATE TABLE trips (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    created_by_user_id BIGINT NOT NULL,
    destination VARCHAR(200) NOT NULL,
    departure_date DATE NOT NULL,
    return_date DATE NOT NULL,
    loan_amount DECIMAL(18,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    approved_by_user_id BIGINT,
    approved_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (created_by_user_id) REFERENCES users(id),
    FOREIGN KEY (approved_by_user_id) REFERENCES users(id),
    INDEX idx_trip_tenant_status (tenant_id, status),
    INDEX idx_trip_customer (customer_id)
);

-- TRIP_ASSIGNMENTS TABLE
CREATE TABLE trip_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    trip_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_trip_assignments_trip (trip_id),
    INDEX idx_trip_assignments_user (user_id)
);

-- NOTIFICATION_LOGS TABLE
CREATE TABLE notification_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT,
    recipient VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(30) NOT NULL DEFAULT 'WHATSAPP',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    provider_message_sid VARCHAR(100),
    error_message VARCHAR(500),
    retry_count INT NOT NULL DEFAULT 0,
    sent_at TIMESTAMP,
    delivered_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_notification_status (status),
    INDEX idx_notification_tenant (tenant_id)
);

-- AUDIT_LOGS TABLE
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT,
    user_id BIGINT,
    action VARCHAR(150) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    details TEXT,
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_audit_tenant_user (tenant_id, user_id),
    INDEX idx_audit_timestamp (timestamp)
);
```

---

## 6. SECURITY IMPLEMENTATION

### JWT Authentication Flow

```
1. User sends credentials → POST /api/auth/login
2. UserService validates credentials
3. JwtService generates token with claims:
   - username
   - userId
   - tenantId
   - roles
4. Token returned to client
5. Client includes token in header: Authorization: Bearer <token>
6. JwtAuthenticationFilter intercepts request
7. Extracts & validates token
8. Sets SecurityContext & TenantContext
9. Request proceeds with authentication
```

### Security Configuration

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
```

---

## 7. ASYNC PROCESSING & RETRY MECHANISM

### Configuration

```java
@Configuration
@EnableAsync
@EnableRetry
public class AsyncConfiguration {
    
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
}
```

### Usage

```java
@Async
@Retryable(
    maxAttempts = 3,
    backoff = @Backoff(delay = 2000, multiplier = 2)
)
public void sendWhatsAppNotification(WhatsAppMessageRequest request) {
    // Async processing with automatic retry on failure
}
```

---

## 8. API DOCUMENTATION

### Swagger/OpenAPI

**Access:** `http://localhost:8080/swagger-ui.html`

**Authentication:** All endpoints (except `/api/auth/**`) require JWT token

**Header Format:**
```
Authorization: Bearer <your-jwt-token>
```

---

## 9. DEPLOYMENT GUIDE

### Local Development

1. **Prerequisites:**
   - Java 21
   - MySQL 8.0+
   - Maven 3.8+

2. **Database Setup:**
```sql
CREATE DATABASE triploan_db;
```

3. **Configuration:**
Edit `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/triploan_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

twilio.accountSid=YOUR_TWILIO_SID
twilio.authToken=YOUR_TWILIO_TOKEN
twilio.whatsappNumber=whatsapp:+14155238886

app.jwt.secret=YOUR_256_BIT_SECRET_KEY
```

4. **Run Application:**
```bash
mvn clean install
mvn spring-boot:run
```

### Production Deployment (Docker)

**Dockerfile:**
```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/TripsManagement-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**docker-compose.yml:**
```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_DATABASE: triploan_db
      MYSQL_ROOT_PASSWORD: rootpassword
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/triploan_db
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: rootpassword
      JWT_SECRET: ${JWT_SECRET}
      TWILIO_ACCOUNT_SID: ${TWILIO_ACCOUNT_SID}
      TWILIO_AUTH_TOKEN: ${TWILIO_AUTH_TOKEN}
    depends_on:
      - mysql

volumes:
  mysql-data:
```

**Deploy:**
```bash
docker-compose up -d
```

---

## 10. TESTING WORKFLOW

### 1. Create Tenant
```sql
INSERT INTO tenants (name, code, is_active) 
VALUES ('Demo Company', 'DEMO', TRUE);
```

### 2. Register User
```bash
POST http://localhost:8080/api/auth/register
{
  "tenantId": 1,
  "username": "admin",
  "fullName": "Admin User",
  "email": "admin@demo.com",
  "password": "password123",
  "phoneNumber": "+1234567890",
  "roleIds": [1]
}
```

### 3. Login
```bash
POST http://localhost:8080/api/auth/login
{
  "username": "admin",
  "password": "password123"
}
```

### 4. Create Customer
```bash
POST http://localhost:8080/api/customers
Authorization: Bearer <token>
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "whatsappNumber": "+1234567890",
  "address": "123 Main St"
}
```

### 5. Create Trip
```bash
POST http://localhost:8080/api/trips
Authorization: Bearer <token>
{
  "customerId": 1,
  "destination": "Paris",
  "departureDate": "2025-06-01",
  "returnDate": "2025-06-15",
  "loanAmount": 5000.00,
  "interestRate": 10.00
}
```

---

## 11. PRODUCTION BEST PRACTICES

### Security
- ✅ Use strong JWT secrets (256-bit minimum)
- ✅ Enable HTTPS in production
- ✅ Store sensitive config in environment variables
- ✅ Implement rate limiting
- ✅ Enable CORS only for trusted origins

### Performance
- ✅ Add Redis caching for frequently accessed data
- ✅ Configure connection pooling (HikariCP)
- ✅ Enable JPA query caching
- ✅ Index database columns properly

### Monitoring
- ✅ Add Spring Boot Actuator endpoints
- ✅ Integrate with ELK stack for logging
- ✅ Use APM tools (NewRelic, Datadog)
- ✅ Set up health checks

### Scaling
- ✅ Stateless design allows horizontal scaling
- ✅ Use load balancer (NGINX, AWS ALB)
- ✅ Database read replicas for heavy reads
- ✅ Message queue for async tasks (RabbitMQ, Kafka)

---

## 12. FOLDER STRUCTURE

```
TripsManagement/
├── src/main/java/com/TripsManagement/TripsManagement/
│   ├── common/
│   │   ├── ApiResponse.java
│   │   ├── BaseEntity.java
│   │   ├── enums/
│   │   │   ├── TripStatusEnum.java
│   │   │   ├── NotificationStatusEnum.java
│   │   │   └── NotificationType.java
│   │   └── exceptions/
│   │       ├── GlobalExceptionHandler.java
│   │       └── ResourceNotFoundException.java
│   ├── config/
│   │   ├── AsyncConfiguration.java
│   │   └── TwilioConfiguration.java
│   ├── modules/
│   │   ├── user/
│   │   │   ├── UserEntity.java
│   │   │   ├── UserRepositoryInterface.java
│   │   │   ├── UserService.java
│   │   │   ├── AuthController.java
│   │   │   ├── RegisterUserRequest.java
│   │   │   ├── LoginRequest.java
│   │   │   └── LoginResponseDto.java
│   │   ├── role/
│   │   │   ├── RoleEntity.java
│   │   │   └── RoleRepository.java
│   │   ├── tenant/
│   │   │   ├── TenantEntity.java
│   │   │   ├── TenantRepository.java
│   │   │   └── TenantContextManager.java
│   │   ├── trip/
│   │   │   ├── TripEntity.java
│   │   │   ├── TripRepository.java
│   │   │   ├── TripService.java
│   │   │   ├── TripController.java
│   │   │   ├── CreateTripRequest.java
│   │   │   ├── TripResponseDto.java
│   │   │   ├── TripDecisionRequest.java
│   │   │   ├── TripAssignment.java
│   │   │   └── TripAssignmentRepository.java
│   │   ├── customer/
│   │   │   ├── CustomerEntity.java
│   │   │   ├── CustomerRepository.java
│   │   │   ├── CustomerService.java
│   │   │   ├── CustomerController.java
│   │   │   ├── CustomerRequestRecord.java
│   │   │   └── CustomerResponse.java
│   │   ├── notification/
│   │   │   ├── NotificationLogEntity.java
│   │   │   ├── NotificationLogRepository.java
│   │   │   ├── NotificationService.java
│   │   │   ├── NotificationController.java
│   │   │   └── WhatsAppMessageRequest.java
│   │   └── audit/
│   │       ├── AuditLog.java
│   │       ├── AuditLogRepository.java
│   │       └── AuditService.java
│   ├── security/
│   │   ├── JwtService.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── SecurityConfiguration.java
│   │   ├── CustomUserDetailsService.java
│   │   └── SecurityUserPrincipal.java
│   ├── services/
│   │   └── TwilioWhatsAppMessagingService.java
│   └── TripsManagementApplication.java
├── src/main/resources/
│   ├── application.properties
│   └── database_schema_definition.sql
├── pom.xml
└── README.md
```

---

## 13. CONCLUSION

This system provides a complete, production-ready foundation for a multi-tenant trip loan management platform. All core modules are implemented with:

✅ Clean architecture principles
✅ SOLID design patterns
✅ Comprehensive security
✅ Scalability considerations
✅ Production-grade error handling
✅ Complete audit trails
✅ Async processing
✅ Multi-tenant isolation

The system is ready for immediate deployment and can be extended with additional features as needed.
