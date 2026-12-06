# WEBDEV2 — Week 13 (F1) Checkpoint

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**WEBDEV2 Repository & Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/week13  
**Related INFOMAN1 Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week13

---

## 1. Environment & Versions

- **JDK Target / Runtime:** Java `17` (`pom.xml`), tested on OpenJDK `25` (`17.0.16` reported by Surefire / Java toolchain)
- **Spring Boot:** `4.1.2`
- **MySQL Server:** `9.7.2` (InnoDB, port `3307`, shared database `vetclinic_f1`)
- **Configuration Variables (placeholders in `.env.example`, no secrets in Git):**
  - `DB_URL` (`jdbc:mysql://127.0.0.1:3307/vetclinic_f1`)
  - `DB_USERNAME` (`vetclinic_app`)
  - `DB_PASSWORD` (local environment variable)

---

## 2. Setup & Run Commands

1. Ensure `infoman1/week13/schema.sql`, `seed.sql`, and `views.sql` have been executed on MySQL `vetclinic_f1`.
2. Switch to branch `week13` and set environment variables:
   ```powershell
   git checkout week13
   $env:DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_f1"
   $env:DB_USERNAME="vetclinic_app"
   $env:DB_PASSWORD="<local-password>"
   ```
3. Run tests and start the server:
   ```powershell
   .\mvnw.cmd test
   .\mvnw.cmd spring-boot:run
   ```
4. Open `http://localhost:8080/` in a browser.

---

## 3. Feature-to-Test & Evidence Map

| Requirement | Implementation / Files | Evidence |
|---|---|---|
| R1: Connect existing Spring Boot clinic API to MySQL `vetclinic_f1` without auto-DDL overwrite | `application.properties` (`ddl-auto=validate`, env vars), `.env.example`, `.gitignore` | `mvnw test` passed (`1/1`); startup logs connected to `vetclinic_f1` |
| R2: List pets with pagination & species filter in vanilla JS | `PetController.java`, `PetService.java`, `static/index.html`, `static/app.js` | `docs/week13/evidence/01_list_and_sql_match.txt` |
| R3: Load single pet detail by ID in vanilla JS | `PetController.getById`, `app.js` (`loadPetDetail`) | `docs/week13/evidence/02_detail_and_not_found.txt` (`GET /api/pets/1` -> `200 OK`) |
| R4: Handle empty filter and missing-ID `404` states safely | `GlobalExceptionHandler.java`, `app.js` (`textContent`, error banner) | `docs/week13/evidence/02_detail_and_not_found.txt` (`GET /api/pets/999` -> `404`), `03_empty_filter_and_cors.txt` (`?species=Bird` -> `200`, `content: []`) |
| R5: Expose related owner records via DTO boundary | `OwnerController.java`, `OwnerService.java`, `OwnerSummaryDTO.java` | `docs/week13/evidence/01_list_and_sql_match.txt` (`GET /api/owners` matches `owner` table) |
| R6: Scoped CORS origin policy for local frontend dev | `WebConfig.java` (`localhost:3000`, `localhost:5500`, `127.0.0.1:5500`) | `docs/week13/evidence/03_empty_filter_and_cors.txt` (`localhost:5500` -> `200`; `evil.example` -> `403`) |

---

## 4. Known Defects / Next Milestone Scope

- Full browser create/update/delete forms and atomic multi-record appointment booking are scheduled for **Week 14 (F2)**; Week 13 is intentionally read-only in the browser UI.
- Authentication, password hashing, and role-based route protection are scheduled for **Week 15 (F3)**.

---

## 5. Change Log

- Branched `week13` from `week11`.
- Removed leftover Week 7–9 non-veterinary lab files (`Task*`, `User*`, `Department*`, `Employee*`, `Student*`, `Course*`, `Enrollment*`, `Week9LabRunner`, `templates/`).
- Switched `application.properties` to environment variable placeholders and `ddl-auto=validate`; added `.env.example` and `.gitignore` rules.
- Added `OwnerSummaryDTO`, `OwnerService`, `OwnerController` (`GET /api/owners`, `GET /api/owners/{id}`), scoped CORS origins in `WebConfig.java`, and vanilla JS read/detail UI (`static/index.html`, `static/app.js`).
- Added `docs/week13/lecture.md`, `docs/week13/checkpoint.md`, `docs/week13/evidence/`, and updated `API.md`.