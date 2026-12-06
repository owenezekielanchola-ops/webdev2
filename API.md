# Veterinary Clinic REST API Documentation

Base URL: `http://localhost:8080`
Frontend UI (Week 13 F1): `http://localhost:8080/` (`src/main/resources/static/index.html`)

CORS is configured on `/api/**` for `http://localhost:3000`, `http://localhost:5500`, and `http://127.0.0.1:5500` (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`, credentials allowed).

---

## Pet Endpoints (`/api/pets`)

| Method | Path | Description | Request Body / Params | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/pets` | List pets with pagination, sorting, and optional species filter | Query: `page`, `size`, `sort`, `direction`, `species` | `200 OK` (`Page<PetDTO>`) | `500` |
| `GET` | `/api/pets/{id}` | Get a single pet by ID | Path: `id` | `200 OK` (`PetDTO`) | `404`, `500` |
| `POST` | `/api/pets` | Create a new pet | JSON: `CreatePetRequest` | `201 Created` | `400`, `404`, `409`, `500` |
| `PUT` | `/api/pets/{id}` | Full update of an existing pet | Path: `id`, JSON: `UpdatePetRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `PATCH` | `/api/pets/{id}` | Partial update of an existing pet | Path: `id`, JSON: `UpdatePetRequest` | `200 OK` | `400`, `404`, `409`, `500` |
| `DELETE` | `/api/pets/{id}` | Delete a pet by ID | Path: `id` | `204 No Content` | `404`, `500` |

## Owner Read Endpoints (`/api/owners`, added in Week 13)

| Method | Path | Description | Request Body / Params | Success Status | Error Statuses |
|---|---|---|---|---|---|
| `GET` | `/api/owners` | List registered pet owners with pagination | Query: `page`, `size` | `200 OK` (`Page<OwnerSummaryDTO>`) | `500` |
| `GET` | `/api/owners/{id}` | Get a single owner summary by ID | Path: `id` | `200 OK` (`OwnerSummaryDTO`) | `404`, `500` |

## Structured Error Shape (`ErrorResponse`)

```json
{
  "status": 404,
  "message": "Pet not found with id: 999",
  "timestamp": "2026-12-06T18:35:32.7086588",
  "errors": null
}
```