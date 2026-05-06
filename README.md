# tax-return-service

A small HMRC-style Tax Return CRUD service built with **Spring Boot 3.2** on **Java 21**, backed by an in-memory **H2** database. Designed as a clean, well-tested example of a typical service layer in a UK Government delivery context.

The codebase exercises the practices a Java Developer is expected to apply on a CGI client engagement:

- Layered architecture: Controller, Service, Repository, DTO, Exception handler.
- Bean Validation on incoming requests (Jakarta).
- Centralised error handling with `@RestControllerAdvice` and structured error bodies.
- A solid test pyramid: **JUnit 5 + Mockito** for unit tests, **MockMvc** for controller-layer integration, and **Cucumber** for behaviour-driven scenarios.

## Domain

A `TaxReturn` represents a single submission for one taxpayer in one tax year.

| Field | Type | Notes |
|---|---|---|
| `id` | Long | Auto-generated primary key |
| `taxpayerRef` | String | HMRC NINO-style: 2 letters, 6 digits, 1 letter |
| `taxYear` | String | UK format, e.g. `2025/26` |
| `totalIncome` | BigDecimal | Non-negative |
| `taxDue` | BigDecimal | Non-negative |
| `status` | enum | `DRAFT`, `SUBMITTED`, `PROCESSED`, `REJECTED` |
| `submittedAt` | Instant | Set on creation |

A combination of `taxpayerRef` and `taxYear` must be unique. A duplicate submission returns `409 Conflict`.

## Tech stack

- Java 21
- Spring Boot 3.2.12 (Web, Data JPA, Validation, Actuator)
- H2 in-memory database
- JUnit 5, Mockito, AssertJ
- Cucumber 7 (cucumber-spring + JUnit Platform engine)
- Maven Wrapper (Maven 3.9.9)

## Project layout

```
src/main/java/uk/co/haseebkhalil/taxreturn/
  TaxReturnServiceApplication.java
  controller/    REST controller
  service/       Business logic
  repository/    Spring Data JPA
  model/         JPA entity + status enum
  dto/           Request and response DTOs
  exception/     Custom exceptions and global handler

src/test/java/uk/co/haseebkhalil/taxreturn/
  service/       Unit tests with Mockito
  controller/    MockMvc integration tests
  bdd/           Cucumber configuration and step definitions

src/test/resources/features/
  tax_return_lifecycle.feature
```

## Run locally

Prerequisites: JDK 21 on the path.

```
./mvnw spring-boot:run
```

The service starts on port `8080`. The H2 console is exposed at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:taxreturndb`, user `sa`, blank password).

## API

| Method | Path | Description | Success status |
|---|---|---|---|
| POST | `/api/v1/tax-returns` | Create a new tax return | 201 |
| GET | `/api/v1/tax-returns` | List all (or by `?taxpayerRef=...`) | 200 |
| GET | `/api/v1/tax-returns/{id}` | Retrieve one | 200 |
| PUT | `/api/v1/tax-returns/{id}` | Update an existing return | 200 |
| DELETE | `/api/v1/tax-returns/{id}` | Delete a return | 204 |

### Sample request

```
curl -X POST http://localhost:8080/api/v1/tax-returns \
  -H "Content-Type: application/json" \
  -d '{
    "taxpayerRef": "AB123456C",
    "taxYear": "2025/26",
    "totalIncome": 48000.00,
    "taxDue": 7486.00,
    "status": "SUBMITTED"
  }'
```

### Error responses

Validation failures return `400` with structured `fieldErrors`:

```
{
  "timestamp": "2026-05-06T11:12:57Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": {
    "taxpayerRef": "taxpayerRef must match HMRC NINO style: 2 letters, 6 digits, 1 letter"
  }
}
```

Duplicate `taxpayerRef + taxYear` returns `409 Conflict`. A missing `id` returns `404 Not Found`.

## Tests

Run the full suite:

```
./mvnw test
```

Expected: **22 tests, 0 failures, 0 errors, 0 skipped** (11 service unit tests, 6 controller integration tests, 5 BDD scenarios).

### Run only unit tests

```
./mvnw -Dtest='TaxReturnServiceTest' test
```

### Run only Cucumber BDD scenarios

```
./mvnw -Dtest='CucumberRunnerTest' test
```

Feature file: `src/test/resources/features/tax_return_lifecycle.feature`.

## Build

```
./mvnw clean package
java -jar target/tax-return-service.jar
```

## Health check

```
curl http://localhost:8080/actuator/health
```

## Notes

- H2 is used so the project runs anywhere with no external database. Swapping in PostgreSQL is a properties-file change plus a driver dependency.
- All entity mapping uses `jakarta.persistence`, in line with Spring Boot 3.x.
