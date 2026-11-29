# ByteVault Media - Payment Service

A Spring Boot microservice for **simulated** payments. It does not connect to a real payment provider or charge money.

## Requirements
- Java 17+
- Maven 3.9+
- MySQL 8+
- Eureka Server at `http://localhost:8761`

## Service configuration
- Port: `8005`
- Eureka name: `PAYMENT-SERVICE`
- Database: `bytevault_payment`

Set environment variables or edit `src/main/resources/application.properties`:
- `PAYMENT_DB_URL` default: `jdbc:mysql://localhost:3306/bytevault_payment?createDatabaseIfNotExist=true`
- `PAYMENT_DB_USERNAME` default: `root`
- `PAYMENT_DB_PASSWORD` default: `root` (placeholder; replace with your own local password)
- `EUREKA_URL` default: `http://localhost:8761/eureka/`

## Build and run
```bash
mvn clean test
mvn spring-boot:run
```
The JPA schema is created/updated automatically in development. Use migrations in production.

## APIs

### Process simulated payment
`POST http://localhost:8005/api/payments/process`

Example JSON:
```json
{
  "orderId": 100,
  "userId": 1,
  "amount": 49.99,
  "paymentMethod": "SIMULATED",
  "simulateFailure": false
}
```
- First request saves a payment record.
- Repeated request for the same orderId returns the existing record (idempotency).
- `simulateFailure: true` creates a simulated FAILED payment; test-only field, remove before real gateway integration.
- Response status is `200 OK` for this endpoint.

### List payments
`GET http://localhost:8005/api/payments`

### Fetch payment by order ID
`GET http://localhost:8005/api/payments/order/100`

### Full refund (simulated)
`POST http://localhost:8005/api/payments/{paymentId}/refund`
Only a SUCCESS payment can be refunded; status becomes REFUNDED.

## Integration reminders
- Add Gateway route `/api/payments/**` to `lb://PAYMENT-SERVICE` if routes are explicit.
- Order Service can call this using OpenFeign and Eureka.
- Order Service must validate user ownership and get the price from Product Service; do not trust a client-provided amount.
- No JWT authorization, gateway, real provider, webhook signature verification, or PCI/payment security is included. Keep it internal for local demo only.
