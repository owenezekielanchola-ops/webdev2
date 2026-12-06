# Veterinary Clinic REST API Documentation

Base URL: `http://localhost:8080`
Frontend UI (Week 15 F3): `http://localhost:8080/` (`src/main/resources/static/index.html`, `app.js`)

Session-cookie authentication + CSRF (`X-CSRF-TOKEN` from `GET /api/auth/csrf`) is enabled on `/api/**`.
CORS is configured on `/api/**` for `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`, credentials allowed).

---

## Health & Authentication Endpoints (`/api/health`, `/api/auth`)

| Method | Path | Access | Description | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/health` | Public | Verify application liveness and MySQL `SELECT 1` connectivity without exposing internals | `200 OK` (`{"status":"UP","database":"UP"}`) | `503` |
| `GET` | `/api/auth/csrf` | Public | Fetch active CSRF header name and token | `200 OK` | `500` |
| `GET` | `/api/auth/me` | Public | Return `{ authenticated, username, role }` | `200 OK` | `500` |
| `POST` | `/api/auth/login` | Public (+ CSRF) | Sign in with `{ username, password }`, creates `HttpOnly` session | `200 OK` (`CurrentUserDTO`) | `400`, `401`, `403` |
| `POST` | `/api/auth/logout` | Authenticated (+ CSRF) | Invalidate session and clear auth context | `200 OK` (`CurrentUserDTO`) | `403` |

## Pet Endpoints (`/api/pets`)

| Method | Path | Required Role | Description | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/pets` | `READER` or `MANAGER` | List pets with pagination, sorting, and optional species filter | `200 OK` (`Page<PetDTO>`) | `401`, `500` |
| `GET` | `/api/pets/{id}` | `READER` or `MANAGER` | Get a single pet by ID | `200 OK` (`PetDTO`) | `401`, `404`, `500` |
| `POST` | `/api/pets` | `MANAGER` (+ CSRF) | Register a new pet (`ownerId` required) | `201 Created` | `400`, `401`, `403`, `404`, `409` |
| `PUT` | `/api/pets/{id}` | `MANAGER` (+ CSRF) | Full update (`microchipNumber`, `name`, `species`, `ownerId` required) | `200 OK` | `400`, `401`, `403`, `404`, `409` |
| `PATCH` | `/api/pets/{id}` | `MANAGER` (+ CSRF) | Partial update of changed fields only | `200 OK` | `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/pets/{id}` | `MANAGER` (+ CSRF) | Delete pet (blocked with `409` if appointments or vaccination records exist) | `204 No Content` | `401`, `403`, `404`, `409` |

## Owner Endpoints (`/api/owners`)

| Method | Path | Required Role | Description | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/owners` | `READER` or `MANAGER` | List registered pet owners with pagination | `200 OK` (`Page<OwnerSummaryDTO>`) | `401`, `500` |
| `GET` | `/api/owners/{id}` | `READER` or `MANAGER` | Get a single owner by ID | `200 OK` (`OwnerSummaryDTO`) | `401`, `404`, `500` |
| `POST` | `/api/owners` | `MANAGER` (+ CSRF) | Create a new owner (unique phone and email) | `201 Created` | `400`, `401`, `403`, `409` |
| `PUT` | `/api/owners/{id}` | `MANAGER` (+ CSRF) | Full update (`fullName`, `phone`, `email` required) | `200 OK` | `400`, `401`, `403`, `404`, `409` |
| `PATCH` | `/api/owners/{id}` | `MANAGER` (+ CSRF) | Partial update of changed owner fields | `200 OK` | `400`, `401`, `403`, `404`, `409` |
| `DELETE` | `/api/owners/{id}` | `MANAGER` (+ CSRF) | Delete owner (blocked with `409` if pets are still linked) | `204 No Content` | `401`, `403`, `404`, `409` |

## Vaccine & Atomic Workflow Endpoints (`/api/vaccines`, `/api/vaccinations`)

| Method | Path | Required Role | Description | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/vaccines` | `READER` or `MANAGER` | List vaccines with remaining `stockDoses` | `200 OK` (`List<VaccineSummaryDTO>`) | `401`, `500` |
| `GET` | `/api/vaccinations` | `READER` or `MANAGER` | List recorded vaccinations | `200 OK` (`List<VaccinationRecordDTO>`) | `401`, `500` |
| `POST` | `/api/vaccinations` | `MANAGER` (+ CSRF) | Atomically decrement `vaccine.stock_doses` (`> 0`), compute `nextDueDate`, and insert `vaccination_record` | `201 Created` | `400`, `401`, `403`, `404`, `409` |
