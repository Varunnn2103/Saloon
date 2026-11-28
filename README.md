# Saloon Booking Platform - Monolithic Architecture

A production-ready, modular Spring Boot monolithic backend for the Saloon Booking Platform. This project has been migrated from a distributed microservice setup into a clean, unified monolithic architecture.

## Architecture Overview

All domain boundaries from the legacy microservices are consolidated into a single Spring Boot application under `com.varun.saloon`:

```
c:\Users\Admin\Documents\varundev\Saloon_Booking_Backend-master\
├── src/
│   ├── main/
│   │   ├── java/com/varun/saloon/
│   │   │   ├── SaloonBookingApplication.java   # Spring Boot Application Entry Point
│   │   │   ├── common/                          # Global Config, Security, Exception Handlers
│   │   │   │   ├── config/                      # CORS Configuration
│   │   │   │   ├── controller/                  # Landing Controller ("/")
│   │   │   │   ├── dto/                         # ApiErrorResponse
│   │   │   │   ├── exception/                   # GlobalExceptionHandler, CustomException
│   │   │   │   └── security/                    # SecurityConfig, JwtAuthenticationFilter
│   │   │   ├── user/                            # User & Authentication Domain
│   │   │   │   ├── controller/                  # UserController (/api/auth/*, /api/users, etc.)
│   │   │   │   ├── dto/                         # Signup, Login, Owner, User DTOs
│   │   │   │   ├── model/                       # User, Role, RoleConverter (table: saloon_users)
│   │   │   │   ├── repository/                  # UserRepository
│   │   │   │   └── service/                     # UserService, AuthService, JwtTokenService, AdminBootstrap
│   │   │   ├── saloon/                          # Saloon Domain
│   │   │   │   ├── controller/                  # SaloonController (/api/saloons/*)
│   │   │   │   ├── dto/                         # SaloonDTO, SaloonSettingsDTO, BookingRulesDTO
│   │   │   │   ├── mapper/                      # SaloonMapper
│   │   │   │   ├── model/                       # Saloon, BookingRules (table: saloon, saloon_images)
│   │   │   │   ├── repository/                  # SaloonRepository
│   │   │   │   └── service/                     # SaloonService, SaloonServiceImpl
│   │   │   ├── category/                        # Category Domain
│   │   │   │   ├── controller/                  # CategoryController, SaloonCategoryController
│   │   │   │   ├── dto/                         # CategoryDTO
│   │   │   │   ├── model/                       # Category (table: category)
│   │   │   │   ├── repository/                  # CategoryRepository
│   │   │   │   └── service/                     # CategoryService, CategoryServiceImpl
│   │   │   ├── offering/                        # Service Offering Domain
│   │   │   │   ├── controller/                  # ServiceOfferingController, SaloonServiceOfferingController
│   │   │   │   ├── dto/                         # ServiceDTO
│   │   │   │   ├── model/                       # ServiceOffering (table: service_offering)
│   │   │   │   ├── repository/                  # ServiceOfferingRepository
│   │   │   │   └── service/                     # ServiceOfferingService, ServiceOfferingServiceImpl
│   │   │   ├── booking/                         # Booking Domain
│   │   │   │   ├── controller/                  # BookingController (/api/bookings/*)
│   │   │   │   ├── dto/                         # BookingDTO, BookingRequest, BookingSlotDTO
│   │   │   │   ├── mapper/                      # BookingMapper
│   │   │   │   ├── model/                       # Booking, BookingStatus, SaloonReport (table: booking, booking_service_ids)
│   │   │   │   ├── repository/                  # BookingRepository
│   │   │   │   └── service/                     # BookingService, BookingServiceImpl
│   │   │   └── payment/                         # Payment Domain (Stripe & Razorpay)
│   │   │       ├── controller/                  # PaymentController (/api/payments/*)
│   │   │       ├── dto/                         # PaymentLinkResponse
│   │   │       ├── model/                       # PaymentOrder, PaymentMethod, PaymentOrderStatus
│   │   │       ├── repository/                  # PaymentOrderRepository
│   │   │       └── service/                     # PaymentService, PaymentServiceImpl
│   │   └── resources/
│   │       ├── application.properties           # Unified Application Configuration
│   │       └── db/migration/
│   │           └── V1__init_monolith_schema.sql # Flyway Database Migrations
│   └── test/
│       └── java/com/varun/saloon/
│           ├── SaloonBookingApplicationTests.java # Context loading, auth workflow & security tests
│           └── booking/
│               └── BookingServiceImplTest.java    # Booking business logic unit tests
├── legacy-microservices-archive/                # Preserved backup of original microservice modules
├── mvnw & mvnw.cmd                              # Maven Wrapper
└── pom.xml                                      # Single, unified Spring Boot root POM
```

## Key Improvements in Monolithic Architecture

1. **Eliminated Network Latency & Remote Calls**:
   In-process direct service method calls (`BookingServiceImpl` directly injects `SaloonService` and `ServiceOfferingService`; `CategoryServiceImpl` and `ServiceOfferingServiceImpl` directly inject `SaloonService`).
2. **Consolidated Data Models & DTOs**:
   Eliminated 5 duplicate `UserDTO`s, 4 duplicate `SaloonDTO`s, duplicate `CategoryDTO`s, and `ServiceDTO`s.
3. **Single Build & Deployment Artifact**:
   One single Maven project. Run `.\mvnw.cmd package` to create `target/saloon-booking-platform-1.0.0-SNAPSHOT.jar`.
4. **Unified Security & Authentication**:
   Single stateless JWT authentication filter (`JwtAuthenticationFilter`) validating tokens across all endpoints with consistent role-based access (`ADMIN`, `OWNER`, `CUSTOMER`).
5. **Unified Error Handling**:
   Consistent `ApiErrorResponse` JSON across all domains with standard HTTP status codes (400, 401, 403, 404, 500).
6. **Unified Database Migrations**:
   Flyway migrations managed centrally in `src/main/resources/db/migration`.
7. **Environment Compatibility**:
   Configured for Java 17 LTS (compatible with JDK 17 through JDK 21).

## Prerequisites

- **Java Development Kit (JDK)**: Java 17 or higher (`java -version`)
- **Database**: PostgreSQL database (or embedded H2 for automated tests)

## Environment Configuration

Configure the database credentials, shared JWT key, and first admin account via environment variables:

```powershell
# Database Connection
$env:DB_URL = "jdbc:postgresql://localhost:5432/saloon_booking"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your-password"

# JWT Secret (Base64 encoded 32-byte key)
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)

# Initial Administrator
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "StrongAdminPassword123!"
$env:APP_ADMIN_EMAIL = "admin@example.com"

# Payment Providers (Optional for local testing, required for live payments)
$env:STRIPE_API_KEY = "sk_test_..."
$env:STRIPE_WEBHOOK_SECRET = "whsec_..."
$env:RAZORPAY_API_KEY = "rzp_test_..."
$env:RAZORPAY_API_SECRET = "..."
```

## Building and Running

### Run automated tests
```powershell
.\mvnw.cmd test
```

### Build the monolithic executable JAR
```powershell
.\mvnw.cmd clean package
```

### Run the application
```powershell
java -jar .\target\saloon-booking-platform-1.0.0-SNAPSHOT.jar
```
Or directly using Maven:
```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on `http://localhost:8080`.

## API Endpoints Reference

### Public & Authentication
- `GET /` - Root health check
- `POST /api/auth/signup` - Customer registration
- `POST /api/auth/login` - User login (returns JWT token)

### Administration
- `POST /api/admin/owners` - Create salon owner account (`ROLE_ADMIN`)
- `POST /api/users` - Create user account (`ROLE_ADMIN`)
- `GET /api/users` - List all users (`ROLE_ADMIN`)
- `GET /api/users/{id}` - Get user by ID (`ROLE_ADMIN` or self)
- `PUT /api/users/{id}` - Update user details (`ROLE_ADMIN` or self)
- `DELETE /api/users/{id}` - Deactivate user (`ROLE_ADMIN` or self)

### Saloons
- `GET /api/saloons` - List all saloons (Public)
- `GET /api/saloons/{id}` - Get saloon by ID (Public)
- `GET /api/saloons/search?city={city}` - Search saloons by city (Public)
- `POST /api/saloons` - Create saloon (`ROLE_OWNER`, `ROLE_ADMIN`)
- `PATCH /api/saloons/{id}` - Update saloon (`ROLE_OWNER`, `ROLE_ADMIN`)
- `PATCH /api/saloons/{id}/settings` - Update saloon booking settings (`ROLE_OWNER`, `ROLE_ADMIN`)
- `GET /api/saloons/mine` - List current owner's saloons (`ROLE_OWNER`, `ROLE_ADMIN`)
- `GET /api/saloons/owner/{ownerId}` - List saloons for specific owner (`ROLE_OWNER`, `ROLE_ADMIN`)

### Categories
- `GET /api/categories/saloon/{saloonId}` - List categories for saloon (Public)
- `GET /api/categories/{id}` - Get category by ID (Public)
- `POST /api/categories/saloon-owner` - Create category (`ROLE_OWNER`, `ROLE_ADMIN`)
- `DELETE /api/categories/saloon-owner/{id}` - Delete category (`ROLE_OWNER`, `ROLE_ADMIN`)

### Service Offerings
- `GET /api/service-offering/saloon/{saloonId}` - List services for saloon (Public)
- `GET /api/service-offering/{id}` - Get service by ID (Public)
- `GET /api/service-offering/list/{ids}` - Get services by comma-separated IDs (Public)
- `POST /api/service-offering/saloon-owner` - Create service (`ROLE_OWNER`, `ROLE_ADMIN`)
- `POST /api/service-offering/saloon-owner/{id}` - Update service (`ROLE_OWNER`, `ROLE_ADMIN`)

### Bookings
- `POST /api/bookings?saloonId={id}` - Create booking (`ROLE_CUSTOMER`)
- `GET /api/bookings/customer` - View customer's booking history (`ROLE_CUSTOMER`, `ROLE_ADMIN`)
- `GET /api/bookings/{id}` - View booking details (`ROLE_CUSTOMER`, `ROLE_OWNER`, `ROLE_ADMIN`)
- `PUT /api/bookings/{id}/status?status={STATUS}` - Update booking status (`ROLE_OWNER`, `ROLE_ADMIN`)
- `GET /api/bookings/slots/saloon/{saloonId}/date/{date}` - Get booked slots for date (Public)
- `GET /api/bookings/report?saloonId={id}` - Get saloon revenue report (`ROLE_OWNER`, `ROLE_ADMIN`)
- `GET /api/bookings?page=0&size=20` - Paginated saloon bookings (`ROLE_OWNER`, `ROLE_ADMIN`)

### Payments
- `POST /api/payments/create?paymentMethod={RAZORPAY|STRIPE}` - Create payment order (`ROLE_CUSTOMER`)
- `GET /api/payments/{id}` - Get payment order by ID (`ROLE_CUSTOMER`, `ROLE_ADMIN`)
- `PATCH /api/payments/{proceed}?paymentId={id}&paymentLinkId={linkId}` - Complete Razorpay payment (`ROLE_CUSTOMER`)
- `POST /api/payments/webhooks/stripe` - Stripe webhook handler (Public)
