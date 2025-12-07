# RideShare Backend

Spring Boot + MongoDB backend that implements JWT auth, ride requests, driver acceptance, and ride completion flows from the Student Helper PRD.

## Key Features

- MongoDB-backed `User`/`Ride` models with DTO-driven API.
- JWT registration/login (`ROLE_USER`, `ROLE_DRIVER`).
- Passenger ride request + ride listing.
- Driver pending requests + accept endpoint.
- Shared endpoint to mark rides complete when status is `ACCEPTED`.
- Global validation and exception handling with consistent error payloads.

## Endpoints

| Role | Method | Path | Description |
| --- | --- | --- | --- |
| PUBLIC | POST | `/api/auth/register` | Register a user/driver and return a JWT |
| PUBLIC | POST | `/api/auth/login` | Login and receive a JWT |
| USER | POST | `/api/v1/rides` | Create a ride request (logged-in users only) |
| USER | GET | `/api/v1/user/rides` | List rides created by the logged-in user |
| DRIVER | GET | `/api/v1/driver/rides/requests` | View all rides with `REQUESTED` status |
| DRIVER | POST | `/api/v1/driver/rides/{id}/accept` | Accept a ride request |
| USER/DRIVER | POST | `/api/v1/rides/{id}/complete` | Mark an `ACCEPTED` ride as `COMPLETED` |

## Running

1. Start MongoDB locally (default URI: `mongodb://localhost:27017/rideshare_db`).
2. Build and run:

```bash
mvn spring-boot:run
```

3. Send JWT in `Authorization: Bearer <token>` for protected endpoints.

## Sample CURL

```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"1234","role":"ROLE_USER"}'

curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"driver1","password":"abcd","role":"ROLE_DRIVER"}'

curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"1234"}'

curl -X POST http://localhost:8081/api/v1/rides \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'
```
