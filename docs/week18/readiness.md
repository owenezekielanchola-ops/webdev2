# WEBDEV2 — Ongoing Assessment 6: Release-Readiness Audit

*(Administrative readiness audit only; separate from the final-exam rubric.)*

## 1. Source Location, Document Index & Video Reference

- **WEBDEV2 Repository & Final Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/finals (branch `finals` created from `week17`, Spring Boot + vanilla JS app at branch root `/`)
- **Document Index:** `docs/week18/submission.md`, `docs/week18/lecture.md`, `docs/week18/test_report.md`, `docs/week18/readiness.md`, `docs/week18/evidence/` (`01`–`03`), `docs/week17/setup.md`, `docs/week17/user_guide.md`, `API.md`, `.env.example`
- **Linked INFOMAN1 Release:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week18
- **Unlisted YouTube Walkthrough:** https://youtu.be/D6BiIYKvztw (`12:40`, Unlisted, course-labeled chapter index in description)

## 2. Requirement-to-Document & Video Timestamp Map

| Requirement | Code / Document Location | Video Timestamp |
|---|---|---|
| Project identity, topology & setup | `docs/week18/submission.md`, `docs/week17/setup.md`, `.env.example` | `0:00`–`0:23` |
| Relational schema, constraints, 3NF & delete policy (`INFOMAN1`) | `infoman1/week18/release/01_schema.sql`, `infoman1/week13/lecture.md` | `0:23`–`1:07` |
| Layered architecture, DTOs & validation | `app.js`, `PetController`, `CreatePetRequest`, `PetService`, `PetRepository`, `GlobalExceptionHandler`, `API.md` | `1:07`–`2:28` |
| Two-resource vanilla JS CRUD, UI states & MySQL persistence | `src/main/resources/static/index.html`, `app.js`, `OwnerController`, `PetController`, `docs/week17/user_guide.md` | `2:28`–`6:33` |
| Joined report/view, `LEFT JOIN` & `EXPLAIN` (`INFOMAN1`) | `infoman1/week18/release/03_views.sql`, `infoman1/week18/evidence/03_report_and_explain_verification.txt` | `6:33`–`7:42` |
| Atomic workflow commit/rollback, concurrency & savepoints | `VaccinationService.java`, `VaccineRepository.java`, `VaccinationMySqlIntegrationTest.java`, `infoman1/week18/evidence/04_sql_savepoint_proof.txt` | `7:42`–`9:53` |
| Security (`BCrypt`, sessions, roles, CSRF, direct API) & MySQL least privilege | `SecurityConfig.java`, `AuthController.java`, `docs/week15/security_tests.md`, `infoman1/week18/evidence/05_grants_denials_revoke_restore.txt` | `9:53`–`11:16` |
| Automated tests (`14/14`), bug fixes, packaged JAR restart, tradeoffs & limitations | `docs/week18/test_report.md`, `docs/week16/defects.md`, `docs/week18/evidence/` (`01`–`03`), `docs/week18/lecture.md` | `11:16`–`12:40` |

## 3. Individual Ownership & Known-Limitations Declaration

- **Ownership:** Solo work by **Owen Ezekiel A. Anchola** (`2511003`) across frontend, Spring Boot API/security, automated tests, and MySQL database release.
- **Known Limitations:** Local packaged JAR rehearsal (`http://127.0.0.1:8080/`); remote cloud hosting omitted (TLS reverse-proxy properties documented in `application-release.properties`); wide tables scroll horizontally at `375px` width; zero real secrets or production data in Git.

## 4. Repository, Access & Video Verification Checklist

- [x] `finals` branch created cleanly from `week17`, synced to `origin/finals`, passes `.\mvnw.cmd clean verify` (`14/14`), and includes `.env.example` with zero leaked secrets.
- [x] `docs/week18/submission.md`, `lecture.md`, `test_report.md`, `readiness.md`, and `evidence/` (`01`–`03`) present and linked from `submission.md`.
- [x] Repository permissions and deliverable URLs verified for assessor access (`webdev2/tree/finals` and `infoman1/tree/main/week18`).
- [x] Unlisted YouTube walkthrough (`https://youtu.be/D6BiIYKvztw`, `12:40`) verified as **Unlisted** (not Private), chapter-indexed from `0:00` to `12:40`, with legible code/UI capture, clear narrated audio/transcript, and zero visible passwords.
