# WEBDEV2 — Week 13 (F1): Connect the Vanilla JS Frontend

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Branch:** `week13` (branched from `week11`)

---

## 1. Baseline Audit & Architecture Split

### Baseline Audit (`week11` → `week13`)

| Component | Status on `week11` | Week 13 Action |
|---|---|---|
| Pet CRUD API & Validation | Working (`PetController`, `PetService`, `CreatePetRequest`, `UpdatePetRequest`, `GlobalExceptionHandler`) | Preserved and connected to `vetclinic_f1` |
| Owner Read Endpoint | Missing (`OwnerRepository` existed with no controller/DTO) | Added `OwnerSummaryDTO`, `OwnerService`, `OwnerController` (`GET /api/owners`, `GET /api/owners/{id}`) |
| Database Config & DDL Safety | Hardcoded MySQL password and `ddl-auto=create` | Replaced with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` placeholders and `ddl-auto=validate` |
| Leftover Lab Classes | Unused `Task*`, `User*`, `Department*`, `Employee*`, `Student*`, `Course*`, `Enrollment*`, `Week9LabRunner` | Removed on `week13` so `ddl-auto=validate` cleanly validates Veterinary Clinic tables |
| Vanilla JS Read UI | Missing (only old Thymeleaf `task-*` templates) | Added `static/index.html` and `static/app.js` with list, filter, detail lookup, empty, and error states |

### Architecture & Data-Flow Diagram

```mermaid
flowchart LR
    Browser["Vanilla HTML/JS (index.html + app.js)"] -->|"HTTP GET /api/pets, /api/owners (JSON)"| Controller["Spring Boot Controllers (PetController, OwnerController)"]
    Controller -->|"Calls business methods"| Service["Services (PetService, OwnerService) -> DTO Mapping"]
    Service -->|"Spring Data JPA"| Repo["Repositories (PetRepository, OwnerRepository)"]
    Repo -->|"JDBC parameterized SQL"| DB[("MySQL 9.7.2 vetclinic_f1")]
```

In this decoupled setup, the vanilla HTML/JS browser frontend handles display and user clicks, the Spring Boot REST API enforces validation and business rules, and MySQL stores the records and integrity constraints. The browser never connects directly to MySQL and only receives JSON over HTTP from `http://localhost:8080/api/...`.

---

## 2. Endpoint Contract & DTO Boundary

| Method | Path | Request Params / Body | Success Response (`200 OK`) | Error Response |
|---|---|---|---|---|
| `GET` | `/api/pets` | `page` (default `0`), `size` (default `20`), `sort`, `direction`, `species` (optional) | `Page<PetDTO>` (`content` array + pagination metadata) | `500` (`ErrorResponse`) |
| `GET` | `/api/pets/{id}` | Path variable `id` | `PetDTO` (`id`, `microchipNumber`, `name`, `species`, `breed`, `ownerId`) | `404` (`Pet not found with id: {id}`) |
| `GET` | `/api/owners` | `page` (default `0`), `size` (default `20`) | `Page<OwnerSummaryDTO>` (`content` array + pagination metadata) | `500` (`ErrorResponse`) |
| `GET` | `/api/owners/{id}` | Path variable `id` | `OwnerSummaryDTO` (`id`, `fullName`, `phone`, `email`) | `404` (`Owner not found with id: {id}`) |

My `GET /api/pets` endpoint returns a Spring `Page` JSON object where the pet rows sit inside the `content` array rather than a top-level array, while `GET /api/pets/{id}` returns a single `PetDTO` or `404` with a structured `ErrorResponse`. Returning DTOs mapped in `PetService` instead of raw JPA entities prevents Hibernate lazy-loading errors and avoids exposing internal entity relationships in JSON. When a species filter matches nothing, `/api/pets` returns `200 OK` with an empty `content` array rather than throwing a `404`.

---

## 3. Origins, CORS & Browser Configuration

Each web origin is defined by its scheme, host and port. Therefore, `http://localhost:5500` and `http://localhost:8080` are two distinct origins in the eyes of the browser. Unlike using `mode: "no-cors"` which results in incomprehensible 'opaque' responses, nor using CORS as a proxy for server security, I have specifically configured `WebConfig.java` to accept just recognised origins on my local development environment (`http://localhost:3000`, `http://localhost:5500`, `http://127.0.0.1:5500`). Despite my static web page also being hosted on origin `8080`, browser JS will never hold or save database or other sensitive information.

---

## 4. Network Diagnosis & SQL / API / UI Comparison

Using DevTools Network and HTTP checks, I separate a connection refused error (backend down or wrong port) from a `404` path/ID miss, a `500` backend exception, or a CORS block. When testing a missing pet ID (`/api/pets/999`), the Network response returned status `404` with `Pet not found with id: 999`, while a valid `GET /api/pets` call returned `200` and matched the exact four rows in the MySQL `pet` table (`docs/week13/evidence/01_list_and_sql_match.txt`, `02_detail_and_not_found.txt`, `03_empty_filter_and_cors.txt`).