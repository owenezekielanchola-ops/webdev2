# WEBDEV2 — Week 18 Final Examination Submission

- **Student / Contributor:** Owen Ezekiel A. Anchola (Student ID: `2511003`, solo project)
- **WEBDEV2 Repository & Final Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/finals (Spring Boot + vanilla JS app at branch root `/`)
- **Related INFOMAN1 Final Release Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week18
- **Unlisted YouTube Walkthrough URL:** https://youtu.be/D6BiIYKvztw (Unlisted, `12:40`, combined WEBDEV2 + INFOMAN1 walkthrough with course-labeled chapters)

---

## 1. Documentation & Guides Index

- **Final Setup Guide:** `docs/week17/setup.md` (plus `infoman1/week18/setup.md`)
- **API Contract Documentation:** `API.md` (and `api_tests.json`)
- **User Guide:** `docs/week17/user_guide.md`
- **Final Test Report & Evidence:** `docs/week18/test_report.md` and `docs/week18/evidence/` (`01_final_clean_verify.txt`, `02_browser_uat_results.txt`, `03_packaged_jar_uat_and_restart.txt`)
- **Individual Technical Defense:** `docs/week18/lecture.md`
- **Release-Readiness Audit (OA6):** `docs/week18/readiness.md`

---

## 2. Walkthrough Timestamp Index (Combined Dual-Course Video)

| Timestamp | Course | Chapter | Covered Code / Behavior |
|---|---|---|---|
| `0:00` | `BOTH` | Project, Release & Topology | `finals` branch, `infoman1/week18/`, Veterinary Clinic requirements, packaged JAR (`:8080`) + MySQL 9.7 (`:3307`) & `.env.example` |
| `0:23` | `INFOMAN1` | ERD, SQL Schema, 3NF & Delete Policy | `week13/lecture.md` ERD, `01_schema.sql` (6 domain tables + `clinic_user`, InnoDB, constraints, `owner_id` FD, `409` delete policy) |
| `1:07` | `WEBDEV2` | Full-Stack Architecture Trace | `app.js` fetch + CSRF -> `PetController` -> `CreatePetRequest` DTO/Validation -> `PetService` -> `PetRepository` -> `GlobalExceptionHandler` |
| `2:28` | `BOTH` | Authenticated Browser CRUD & MySQL Check | `clinic_manager` login, filter/pagination, `400` validation, `Owner` & `Pet` Create/Read/Update + `F5` reload, live MySQL check (`4:46`), duplicate `409`, linked delete `409` & ordered `204` delete |
| `6:33` | `INFOMAN1` | Joined View, Report & EXPLAIN | `v_clinic_appointment_summary` live query, base-row update (`650 -> 700`), `LEFT JOIN` `COUNT(p.id)` (`0`/`2`), `2200.00` total, `EXPLAIN` PK lookups |
| `7:42` | `BOTH` | Business Integrity, Rollback & Savepoints | `POST /api/vaccinations` commit + duplicate `409` rollback verified in MySQL CLI; `VaccinationService` `@Transactional` + `WHERE stock_doses > 0`; SQL `ROLLBACK TO SAVEPOINT` |
| `9:53` | `BOTH` | Roles, Direct API/CSRF & Least Privilege | `staff_reader` read-only UI, live `curl` anonymous `401`, direct API `READER` `403` / missing CSRF `403` / post-logout `401` / BCrypt; `vetclinic_app` (`ERROR 1142`), `vetclinic_report` `DEFINER` view & `REVOKE`/`GRANT` |
| `11:16` | `BOTH` | Automated Tests, Defects, Release & Tradeoffs | `mvnw clean verify` (`14/14`), packaged JAR restart persistence, env-var names, `PetService` `.trim()` & sort allow-list bug fixes, `ddl-auto=validate` & `mysqldump` restore, tradeoffs & limitations (`12:15`–`12:40`) |

---

## 3. Known Limitations

- Verified as a local packaged JAR release (`http://127.0.0.1:8080/`); remote cloud hosting was omitted (TLS reverse-proxy settings are documented in `src/main/resources/application-release.properties`).
- On narrow `375px` mobile viewports, wide data tables scroll horizontally while forms stack cleanly.
