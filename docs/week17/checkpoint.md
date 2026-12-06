# WEBDEV2 — Week 17 (F5) Checkpoint & Release Notes

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**WEBDEV2 Release Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/week17  
**Related INFOMAN1 Release Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week17

---

## 1. Release Summary & Versions

- **Tested Branch:** `week17` (branched from `week16`)
- **Packaged Artifact:** `target/tasktracker-0.0.1-SNAPSHOT.jar` (`.\mvnw.cmd clean verify` — `14/14` tests passed, `0` skipped)
- **Runtime Environment:** Java `17` (`OpenJDK 25`), Spring Boot `4.1.2`, MySQL `9.7.2`
- **Rehearsal Location:** Local packaged release rehearsal (`http://127.0.0.1:8080/`) connected to restored MySQL target `vetclinic_f5_restore` (remote hosting omitted as permitted by Guide 3).
- **Schema Reference:** `infoman1/week17/release/` (`01_schema.sql`–`04_access_control.sql`) and `infoman1/week17/restore_report.md`.

---

## 2. Week 18 Final Walkthrough Outline

| Timestamp | Section | Exact Code / Test Data |
|---|---|---|
| 00:00–01:30 | Architecture, Requirements & Clean Schema | `infoman1/week17/release/` + `webdev2` layering (`Controller` -> `Service` -> `Repository` -> MySQL) |
| 01:30–03:00 | Database Views, Joins & `EXPLAIN` | `v_clinic_appointment_summary`, `LEFT JOIN` counts, `EXPLAIN` plan (`infoman1/week16/verification.sql`) |
| 03:00–05:00 | Browser CRUD, Validation & Atomic Workflow | Login as `clinic_manager`; Owner/Pet CRUD; `409` delete guard; `Rabies Guard` commit (`10 -> 9`) & duplicate rollback |
| 05:00–06:30 | Authentication, CSRF & Least Privilege | `staff_reader` (`READER`) vs `clinic_manager` (`MANAGER`), CSRF header check, `vetclinic_app` & `vetclinic_report` `GRANT`/`REVOKE` |
| 06:30–08:00 | Packaged JAR Release & Backup/Restore Proof | `mvnw clean verify`, `java -jar`, `/api/health`, `vetclinic_f5_restore` restart persistence |

---

## 3. Known Limitations & Change Log

- **Known Limitations:** Remote cloud hosting is not used in this local rehearsal; wide tables scroll horizontally on `375px` mobile viewports.
- **Change Log (since Week 16):** Branched `week17` from `week16`; added `HealthController` (`GET /api/health`), `application-release.properties`, `COOKIE_SECURE` / `FORWARD_HEADERS_STRATEGY` env support in `.env.example`, updated `API.md`, added `publicHealthEndpoint_returns200DatabaseUp` test (`14/14`), built `target/tasktracker-0.0.1-SNAPSHOT.jar`, verified against restored `vetclinic_f5_restore`, and wrote `docs/week17/` handoff docs.
