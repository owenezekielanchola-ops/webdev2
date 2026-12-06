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

During testing, `201`/`200`/`204` responses were returned by Owner and Pet CRUD, poor inputs gave `400` field-level errors, and a missing pet ID returned `404`. `POST /api/vaccinations` decreased stock (`10` to `9`) on success and rolled back on a duplicate (`409`) error so stock stayed unchanged (`docs/week14/evidence/01_crud_and_error_cases.txt`, `02_workflow_commit_and_rollback.txt`). In Week 14 we fixed an issue from Week 13 where `PetService.update` allowed `owner` to be set to `null` and `delete` returned `500` due to foreign key issues; making `owner` mandatory and returning `409 Conflict` addressed this.
