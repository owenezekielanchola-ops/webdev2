# WEBDEV2 — Week 14 (F2) Checkpoint

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**WEBDEV2 Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/week14  
**Related INFOMAN1 Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week14

---

## 1. Setup & Run Commands

1. Ensure INFOMAN1 `week13/schema.sql`, `week13/seed.sql`, `week13/views.sql`, and `week14/migration_f2.sql` have been applied to MySQL `9.7.2` (`vetclinic_f1`).
2. Switch to `week14` and configure environment variables:
   ```powershell
   git switch week14
   $env:DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_f1"
   $env:DB_USERNAME="vetclinic_app"
   $env:DB_PASSWORD="<local-password>"
   ```
3. Run tests and start the app:
   ```powershell
   .\mvnw.cmd test
   .\mvnw.cmd spring-boot:run
   ```
4. Open `http://localhost:8080/` in the browser.

---

## 2. Executed Cases & Feature-to-Evidence Map

| Case | Scenario | Expected & Actual Result | Evidence |
|---|---|---|---|
| 1 | Create Owner (`POST /api/owners`) | `201 Created` (`id=5`), persisted in MySQL `owner` | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 2 | Update (`PUT`) & Partial Update (`PATCH`) Owner | `PUT 200`, `PATCH 200`, updated in MySQL | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 3 | Create Pet with Owner dropdown (`POST /api/pets`) | `201 Created` (`id=5`, `ownerId=5`), persisted in MySQL `pet` | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 4 | Update (`PUT`) & Partial Update (`PATCH`) Pet | `PUT 200`, `PATCH 200`, verified in MySQL | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 5 | Invalid Owner input (`POST /api/owners` blank/invalid) | `400 Bad Request` with `errors[]` field messages; form preserves user input | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 6 | Missing Pet (`GET /api/pets/9999`) | `404 Not Found` (`Pet not found with id: 9999`) | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 7 | Conflict Guards (`409` duplicate microchip, `409` delete Owner with pets, `409` delete Pet with records) | All three returned `409 Conflict` with clear messages; no parent cascade-delete | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 8 | Delete Pet & Owner (`DELETE` `204 No Content`) | Both returned `204`, MySQL row counts returned to `4` | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 9 | Offline Backend Simulation | Stopped server returned network timeout/connection error without losing UI inputs | `docs/week14/evidence/01_crud_and_error_cases.txt` |
| 10 | Atomic Vaccine Workflow Commit (`POST /api/vaccinations`) | `201 Created`, `stock_doses` `10 -> 9` and `vaccination_record` `id=4` inserted in MySQL | `docs/week14/evidence/02_workflow_commit_and_rollback.txt` |
| 11 | Atomic Workflow Post-Write Failure & Rollback | Duplicate `(1, 1, 2026-10-01)` returned `409`; MySQL `stock_doses` stayed `9` (rolled back) | `docs/week14/evidence/02_workflow_commit_and_rollback.txt` |

---

## 3. Known Defects & Change Log

- **Known Defects / Next Week:** Login/logout, password hashing, and role-based access control are scheduled for **Week 15 (F3)**.
- **Change Log:** Branched `week14` from `week13`; added `Owner` full CRUD, `Pet` delete/PUT guardrails, `Vaccine.stockDoses`, atomic `VaccinationService.administerVaccine`, full vanilla JS CRUD + workflow UI (`index.html`, `app.js`), updated `API.md` and `api_tests.json`, and `docs/week14/` evidence.
