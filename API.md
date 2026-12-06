# Veterinary Clinic REST API Documentation

Base URL: `http://localhost:8080`
Frontend UI (Week 14 F2): `http://localhost:8080/` (`src/main/resources/static/index.html`, `app.js`)

CORS is configured on `/api/**` for `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`, credentials allowed).

---

## Pet Endpoints (`/api/pets`)

| Method | Path | Description | Request Body / Params | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/pets` | List pets with pagination, sorting, and optional species filter | Query: `page`, `size`, `sort`, `direction`, `species` | `200 OK` (`Page<PetDTO>`) | `500` |
| `GET` | `/api/pets/{id}` | Get a single pet by ID | Path: `id` | `200 OK` (`PetDTO`) | `404`, `500` |
| `POST` | `/api/pets` | Register a new pet (`ownerId` required) | JSON: `CreatePetRequest` | `201 Created` | `400`, `404`, `409`, `500` |
| `PUT` | `/api/pets/{id}` | Full update (`microchipNumber`, `name`, `species`, `ownerId` required) | Path: `id`, JSON: `UpdatePetRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `PATCH` | `/api/pets/{id}` | Partial update of changed fields only | Path: `id`, JSON: `UpdatePetRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `DELETE` | `/api/pets/{id}` | Delete pet (blocked with `409` if appointments or vaccination records exist) | Path: `id` | `204 No Content` | `404`, `409`, `500` |

## Owner Endpoints (`/api/owners`)

| Method | Path | Description | Request Body / Params | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/owners` | List registered pet owners with pagination | Query: `page`, `size` | `200 OK` (`Page<OwnerSummaryDTO>`) | `500` |
| `GET` | `/api/owners/{id}` | Get a single owner by ID | Path: `id` | `200 OK` (`OwnerSummaryDTO`) | `404`, `500` |
| `POST` | `/api/owners` | Create a new owner (unique phone and email) | JSON: `CreateOwnerRequest` | `201 Created` | `400`, `409`, `500` |
| `PUT` | `/api/owners/{id}` | Full update (`fullName`, `phone`, `email` required) | Path: `id`, JSON: `UpdateOwnerRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `PATCH` | `/api/owners/{id}` | Partial update of changed owner fields | Path: `id`, JSON: `UpdateOwnerRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `DELETE` | `/api/owners/{id}` | Delete owner (blocked with `409` if pets are still linked) | Path: `id` | `204 No Content` | `404`, `409`, `500` |

## Vaccine & Atomic Workflow Endpoints (`/api/vaccines`, `/api/vaccinations`)

| Method | Path | Description | Request Body / Params | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/vaccines` | List vaccines with remaining `stockDoses` | — | `200 OK` (`List<VaccineSummaryDTO>`) | `500` |
| `GET` | `/api/vaccinations` | List recorded vaccinations | — | `200 OK` (`List<VaccinationRecordDTO>`) | `500` |
| `POST` | `/api/vaccinations` | Atomically decrement `vaccine.stock_doses` (`> 0`), compute `nextDueDate`, and insert `vaccination_record` | JSON: `AdministerVaccineRequest` (`petId`, `vaccineId`, `administeredDate`) | `201 Created` (`VaccinationRecordDTO`) | `400`, `404`, `409`, `500` |
