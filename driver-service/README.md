# UrbanGlide Driver Service

Driver management microservice for UrbanGlide Mobility.

## Port
8083

## APIs
- POST `/api/drivers` - create a driver
- GET `/api/drivers` - get all drivers
- GET `/api/drivers/{driverId}` - get a driver
- GET `/api/drivers/available` - get available drivers
- PUT `/api/drivers/{driverId}/availability` - update availability

## Swagger
`http://localhost:8083/swagger-ui/index.html`

## Database
PostgreSQL. For Railway/shared PostgreSQL, set:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

The service registers with Eureka at `http://localhost:8761/eureka`.
