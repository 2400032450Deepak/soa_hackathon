# UrbanGlide Payment Service

Payment processing microservice for UrbanGlide Mobility.

This academic project uses a mock payment flow. No real payment gateway is connected.

## Port
8084

## APIs

- POST `/api/payments` - process a mock payment
- GET `/api/payments/{paymentId}` - get payment by ID
- GET `/api/payments/ride/{rideId}` - get payment by ride ID

## Swagger

`http://localhost:8084/swagger-ui/index.html`

## Database

PostgreSQL.

For Railway/shared PostgreSQL, set:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

The service registers with Eureka at:

`http://localhost:8761/eureka`
