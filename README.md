# FX Deals Management System – SDET Assessment

## Overview
This project implements a **data ingestion system** for FX deals as part of a data warehouse for Bloomberg. It accepts FX deal details via REST API, validates input, persists them into a database, and ensures deduplication at row-level.

The system emphasizes **robust validation, logging, full unit & integration testing, performance testing, and reproducible deployment**.

---

## Technologies
- **Java 17** / Spring Boot 3
- **PostgreSQL** (Dockerized)
- **JUnit 5 & Mockito** – Unit testing
- **Spring MVC Test & REST Assured** – API testing
- **JaCoCo** – Coverage measurement
- **Maven** – Build tool
- **Docker & Docker Compose** – Deployment
- **Postman** – API testing
- **k6** – Performance testing

---

## Features & Functional Requirements

- **Request Fields:**  
  - `dealUniqueId` – Unique deal identifier  
  - `fromCurrencyIsoCode` – Ordering currency  
  - `toCurrencyIsoCode` – Target currency  
  - `dealTimestamp` – Optional; auto-generated if missing  
  - `dealAmount` – Must be > 0  

- **Validation:**  
  - Required fields must be present  
  - Proper data types for each field  
  - Valid ISO currency codes (`USD`, `EUR`)  
  - Reject duplicate `dealUniqueId`  

- **Persistence:**  
  - Each valid row saved in the DB  
  - No rollback; partial successes allowed  
  - Timestamp auto-generated if missing  

- **Error Handling & Logging:**  
  - Graceful handling of invalid payloads  
  - Logs errors and warnings for invalid or duplicate rows  

---

## Project Structure

```
src/main/java/com/example/fxdeals
├── controller/DealController.java
├── entity/Deal.java
├── service/DealService.java
└── repository/DealRepository.java

src/test/java/com/example/fxdeals
├── controller/DealControllerIT.java        # Unit tests
├── controller/DealControllerTest.java  
├── entity/DealEntityTest.java  
├── integration/AbstractIntegratuionTest.java
├── integration/DealApiRestAssuredIT.java  # API & integration tests
├── service/DealServiceTest.java
```

---

## Setup Instructions

### 1. Clone the project
```bash
git clone https://github.com/thechosenn/fxdeals
cd fxdeals
```

### 2. Start PostgreSQL via Docker Compose
```bash
docker-compose up -d
```

### 3. Update database credentials (if needed)
`src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fxdealsdb
    username: fxuser
    password: fxpass
```

---

## Running the Application
```bash
mvn spring-boot:run
```

- Base API URL: `http://localhost:8080/api/deals`  

### Example API Endpoints
- `POST /api/deals` – Create single deal  
- `GET /api/deals/{id}` – Retrieve deal by ID  
- `POST /api/deals/import` – Bulk import deals  

---

## Running Tests & Generating Coverage

### Windows
```powershell
.\run-all.ps1
```

### Linux
```bash
make run-all
```

This executes:  
1. Unit tests (`DealServiceTest`)  
2. Integration/API tests (`DealApiRestAssuredIT`)  
3. Generates **JaCoCo coverage report** (`target/site/jacoco/index.html`)  

**Coverage target:** 100% for core production code (parsing, validation, deduplication, import). Build fails if not met.  

**Exclusions:** trivial getters/setters, bootstrap code.  

---

## API Testing

- Postman collection: `postman/fxdeals-collection.json`  
- Covers:  
  - Success scenarios  
  - Field validation failures  
  - Duplicate deals  
  - Partial import with mixed valid/invalid rows  

- Run using Postman or Newman CLI:
```bash
newman run fxdeals-collection.json
```

---

## Performance Testing

- Tool: **k6**  
- Test endpoints for throughput and response times: `k6/script.js`  
- Example:
```bash
k6 run k6/script.js
```

---

## Coverage & Test Mapping

| Module / Flow       | Unit Tests | Integration/API Tests |
|--------------------|------------|---------------------|
| Deal validation     | ✅         | ✅                   |
| Deduplication       | ✅         | ✅                   |
| Amount > 0          | ✅         | ✅                   |
| Timestamp handling  | ✅         | ✅                   |
| Bulk import         | ✅         | ✅                   |
| Error handling      | ✅         | ✅                   |

---

## Deployment

- Fully reproducible with **Docker Compose**  
- `Makefile` for Linux or `run-all.ps1` for Windows ensures clean checkout → build → test → coverage  
- No manual steps required  

---

## Notes

- All required validations implemented; additional edge cases can be added easily.  
- System ensures **no rollback**, allowing partial success on batch imports.  
- Logging provides visibility for all validation and persistence actions.  
- Full coverage achieved via unit and integration tests.  

