# Saloon Booking Monolith: API and Test Guide

The entire backend now runs as a unified Spring Boot monolithic application
sharing one PostgreSQL database. The code has been consolidated into a single
Maven project under `src/main/java/com/varun/saloon`. Existing API paths are
preserved at the base URL: `http://localhost:8080`.

## Start the application

Set the connection to the PostgreSQL database, shared JWT key, and first-admin password:

```powershell
$env:DB_URL = "postgresql://postgres.qcvbngqffjtxgryfpoyi:Saloon-backend@aws-1-ap-southeast-1.pooler.supabase.com:5432/postgres"
$env:JWT_SECRET = "<base64-encoded-32-byte-key>"
$env:APP_ADMIN_PASSWORD = "VarunSuperAdmin"
```

Generate a local Base64 JWT key rather than reusing a checked-in value:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

The same single `JWT_SECRET` is used across all modules in the monolith.
`APP_ADMIN_USERNAME` defaults to `admin`; `APP_ADMIN_EMAIL`, `APP_ADMIN_PHONE`,
and `APP_ADMIN_FULL_NAME` are optional. Payment creation also needs
`STRIPE_API_KEY`, `STRIPE_WEBHOOK_SECRET`, `RAZORPAY_API_KEY`, and
`RAZORPAY_API_SECRET`, depending on the selected provider.

From the project root, build and run the executable:

```powershell
.\mvnw.cmd clean package
java -jar .\target\saloon-booking-platform-1.0.0-SNAPSHOT.jar
```

Or run directly via Spring Boot Maven plugin:

```powershell
.\mvnw.cmd spring-boot:run
```

The application defaults to port `8080`; set `SERVER_PORT` to change it.
Flyway applies schema migrations automatically on startup before Hibernate
updates the combined schema.

All errors use this JSON shape:

```json
{
  "timestamp": "2026-11-18T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/bookings"
}
```

CORS allows `http://localhost:3000` and `http://localhost:5173`.

## Test flow

### 1. Create a customer and sign in

Public signup always creates a `CUSTOMER`; clients cannot choose a role.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/auth/signup" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "username": "alex.tester",
    "password": "TestPass123!",
    "fullName": "Alex Tester",
    "email": "alex.tester@example.com",
    "phone": "+15550102030"
  }'

$customer = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"alex.tester","password":"TestPass123!"}'
$customerToken = $customer.accessToken

$admin = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"admin","password":"<APP_ADMIN_PASSWORD>"}'
$adminToken = $admin.accessToken
```

Signup returns `201 Created` with an `accessToken`, `tokenType`, and a
password-free user object. Login returns the same response shape with
`200 OK`.

### 2. Create an owner account (admin)

The owner request uses the same fields as signup. Sign in as the created
owner after creation; the endpoint returns the user record, not a token.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/admin/owners" `
  -H "Authorization: Bearer $adminToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "username": "salon.owner",
    "password": "OwnerPass123!",
    "fullName": "Sam Owner",
    "email": "owner@example.com",
    "phone": "+15550102040"
  }'
```

### 3. Create a saloon (owner or admin)

```powershell
$owner = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"salon.owner","password":"OwnerPass123!"}'
$ownerToken = $owner.accessToken

curl.exe -i -X POST "http://localhost:8080/api/saloons" `
  -H "Authorization: Bearer $ownerToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "name": "Northside Cuts",
    "images": ["https://example.com/northside.jpg"],
    "address": "10 Main Street",
    "phoneNumber": "+15550102040",
    "email": "northside@example.com",
    "city": "Austin",
    "openTime": "09:00:00",
    "closeTime": "18:00:00",
    "timezone": "America/Chicago",
    "description": "Walk-ins welcome",
    "bookingRules": {
      "minNoticeMinutes": 60,
      "maxDaysAhead": 30,
      "cancellationWindowHours": 12,
      "bufferMinutes": 10
    }
  }'
```

The owner ID is taken from the token. Use the returned saloon `id` in the
remaining examples. Public browse routes are `GET /api/saloons`,
`GET /api/saloons/{saloonId}`, and `GET /api/saloons/search?city=Austin`.
Owners use `GET /api/saloons/mine`; admins can use
`GET /api/saloons/owner/{ownerId}`. Update a saloon with
`PATCH /api/saloons/{saloonId}` and its settings with
`PATCH /api/saloons/{saloonId}/settings`.

### 4. Create a category and service offering (owner or admin)

```powershell
curl.exe -i -X POST "http://localhost:8080/api/categories/saloon-owner" `
  -H "Authorization: Bearer $ownerToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "name": "Haircuts",
    "image": "https://example.com/haircuts.jpg",
    "saloonId": 1
  }'

curl.exe -i -X POST "http://localhost:8080/api/service-offering/saloon-owner" `
  -H "Authorization: Bearer $ownerToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "name": "Classic Haircut",
    "description": "Wash and haircut",
    "price": 399,
    "duration": 45,
    "saloonId": 1,
    "category": 1,
    "image": "https://example.com/classic-cut.jpg"
  }'
```

The service validates that both referenced records exist and that the
category belongs to the supplied saloon. Browse with
`GET /api/categories/saloon/{saloonId}`,
`GET /api/categories/{categoryId}`,
`GET /api/service-offering/saloon/{saloonId}`,
`GET /api/service-offering/{serviceId}`, or
`GET /api/service-offering/list/{commaSeparatedIds}`. Service updates use
`POST /api/service-offering/saloon-owner/{serviceId}`. Category deletion uses
`DELETE /api/categories/saloon-owner/{categoryId}` and checks ownership.

### 5. Create and inspect a booking (customer)

Use a future start time within the saloon's open hours and the IDs returned
by the previous steps. The server derives the price, duration, and end time
from the selected services; client `endTime` is ignored.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/bookings?saloonId=1" `
  -H "Authorization: Bearer $customerToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "startTime": "2027-01-18T10:00:00",
    "endTime": "2027-01-18T10:01:00",
    "serviceIds": [1]
  }'
```

Customer history is `GET /api/bookings/customer`; booking detail is
`GET /api/bookings/{bookingId}`. Owners can list bookings for their saloons
at `GET /api/bookings?page=0&size=20` (the legacy
`GET /api/bookings/saloons` route remains available), update a status with
`PUT /api/bookings/{bookingId}/status?status=CONFIRMED`, and view a report
with `GET /api/bookings/report?saloonId={saloonId}`. Booked slots for a
specific date are returned by
`GET /api/bookings/slots/saloon/{saloonId}/date/{yyyy-MM-dd}`.

### 6. Create a payment order (customer)

Use the booking response values and configure the corresponding provider
credentials before sending this request.

```powershell
curl.exe -i -X POST "http://localhost:8080/api/payments/create?paymentMethod=STRIPE" `
  -H "Authorization: Bearer $customerToken" `
  -H "Content-Type: application/json" `
  --data-raw '{
    "id": 1,
    "saloonId": 1,
    "customerId": 1,
    "startTime": "2027-01-18T10:00:00",
    "endTime": "2027-01-18T10:45:00",
    "serviceIds": [1],
    "totalPrice": 399
  }'
```

Inspect an order with `GET /api/payments/{paymentOrderId}`. Razorpay
completion uses `PATCH /api/payments/{pathValue}?paymentId={providerPaymentId}&paymentLinkId={providerLinkId}`.
Stripe completion is accepted only through the signed
`POST /api/payments/webhooks/stripe` webhook.
