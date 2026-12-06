# WEBDEV2 — Week 14 (F2): Full Browser CRUD and Business Workflow

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Branch:** `week14` (branched from `week13`)

---

## 1. HTTP, DTO, Form & PUT/PATCH Reasoning

When a form submits, JavaScript calls `e.preventDefault()`, builds a clean JSON payload without fake IDs, and sends it through one `request()` helper that handles JSON bodies, `204 No Content` deletes, and error JSON cleanly. For `Pet`, `POST` creates a new pet from `CreatePetRequest`, `PUT` replaces all required fields, while `PATCH` only updates the fields that changed. Relationship choices come from `/api/owners` and `/api/vaccines` dropdowns so the UI stores the real ID while showing names.

---

## 2. Validation & UI-State Decisions

Browser checks like `required` give quick feedback, but Spring Bean Validation and MySQL constraints are the real bosses if someone bypasses the form. While a request is running, the submit button disables so nobody double-submits, and `finally` turns it back on. If the backend returns `400` field errors or goes offline, the user's typed input stays in the form so they can fix and retry without losing their work.

---

## 3. Delete Policy, Related Records & Atomic Boundary

Before deleting an owner or pet, a confirmation dialog names the exact item so nobody deletes by accident. If an owner still has pets or a pet still has appointments or vaccination records, the backend blocks the delete with `409 Conflict` instead of deleting clinic history. For the vaccine workflow, the frontend only calls one endpoint (`POST /api/vaccinations`), and the backend service owns the transaction, calculates `nextDueDate`, checks stock, and rolls everything back if the second write fails.

---

## 4. Test Results & Repaired Integration Issue

During testing, both Owner and Pet CRUD persisted to MySQL (`201`, `200`, `204`), invalid inputs returned `400` field errors, missing IDs returned `404`, and `POST /api/vaccinations` committed `vaccine.stock_doses` `10 -> 9` with a new `vaccination_record` while rolling back a duplicate post-write failure (`409`) so `stock_doses` stayed unchanged (`docs/week14/evidence/01_crud_and_error_cases.txt`, `02_workflow_commit_and_rollback.txt`). One integration bug we repaired from `week11`/`week13` was `PetService.update()` setting `pet.setOwner(null)` when `ownerId` was omitted (which clashed with `owner_id NOT NULL` in MySQL) and `delete()` throwing `500` on FK conflicts—fixing `PetService` and `OwnerService` to require valid owners and throw `409 Conflict` resolved both cleanly.
