# Courier Tracking System - Spring Boot Microservices

| Module            | Port | Role                                   | Database (own)  | Fields (4 each)                              |
|-------------------|------|----------------------------------------|-----------------|----------------------------------------------|
| discovery-service | 8761 | Eureka Server (service registry)       | -               | -                                            |
| api-gateway       | 8080 | Spring Cloud Gateway + simple web UI   | -               | -                                            |
| customer-service  | 8081 | Customers                              | MySQL `customerdb` | id, name, email, phone                       |
| shipment-service  | 8082 | Shipments                              | MySQL `shipmentdb` | id, trackingNumber, customerId, destination  |
| tracking-service  | 8083 | Tracking events                        | MySQL `trackingdb` | id, trackingNumber, status, location         |

## Inter-service communication (OpenFeign + Eureka)
- customer -> shipment : `GET /api/customers/{id}/shipments`
- shipment -> customer : validates customer when a shipment is created
- shipment -> tracking : creates the first `CREATED` event; `GET /api/shipments/{tn}/details` aggregates all three
- tracking -> shipment : verifies the shipment exists before saving an event

## REST API (all reached through the gateway on :8080)
| Service  | POST (create) | GET (read) | PUT (update) | DELETE |
|----------|---------------|------------|--------------|--------|
| customer | `/api/customers` | `/api/customers`, `/api/customers/{id}`, `/api/customers/{id}/shipments` | `/api/customers/{id}` | `/api/customers/{id}` (409 if the customer still has shipments) |
| shipment | `/api/shipments` | `/api/shipments`, `/api/shipments/{tn}`, `/api/shipments/customer/{id}`, `/api/shipments/{tn}/details` | `/api/shipments/{tn}` (destination) | `/api/shipments/{tn}` (also deletes its tracking history via tracking-service) |
| tracking | `/api/tracking` | `/api/tracking/{tn}` | `/api/tracking/{eventId}` | `/api/tracking/{eventId}`, `/api/tracking/shipment/{tn}` |

The web UI has Edit / Delete buttons for customers, shipments and tracking events.

## Prerequisites
- Java 17+, Maven 3.9+, MySQL 8 running on localhost:3306
- Databases `customerdb`, `shipmentdb`, `trackingdb` are created automatically; tables are created by Hibernate.
- Default login is `root` / `root`. Change the password in each service's `application.yml`
  (`spring.datasource.password`) or set env vars `DB_USERNAME` and `DB_PASSWORD`.

## Run
```bash
mvn clean install            # builds everything and runs all JUnit tests
mvn spring-boot:run -pl discovery-service      # 1st, then wait ~15s
mvn spring-boot:run -pl customer-service       # each in its own terminal
mvn spring-boot:run -pl tracking-service
mvn spring-boot:run -pl shipment-service
mvn spring-boot:run -pl api-gateway
```
- Eureka dashboard: http://localhost:8761
- Web UI (via gateway): http://localhost:8080
- Run only tests: `mvn test`

## Try it from the command line (through the gateway)
```bash
curl -X POST localhost:8080/api/customers -H 'Content-Type: application/json' \
     -d '{"name":"Asha","email":"asha@mail.com","phone":"9876543210"}'
curl -X POST localhost:8080/api/shipments -H 'Content-Type: application/json' \
     -d '{"customerId":1,"destination":"Mysuru"}'
curl -X POST localhost:8080/api/tracking -H 'Content-Type: application/json' \
     -d '{"trackingNumber":"<TN from above>","status":"IN_TRANSIT","location":"Bengaluru Hub"}'
curl localhost:8080/api/shipments/<TN>/details
```
