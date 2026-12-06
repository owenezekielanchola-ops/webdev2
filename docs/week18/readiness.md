# WEBDEV2 — Ongoing Assessment 6: Release-Readiness Audit

*(Administrative readiness audit only; separate from the final-exam rubric.)*

## 1. Requirement-to-Document & Video Timestamp Map

| Requirement | Code / Document Location | Video Timestamp |
|---|---|---|
| Project identity, topology & setup | `docs/week18/submission.md`, `docs/week17/setup.md`, `.env.example` | `00:00`–`01:00` |
| Layered architecture, DTOs & validation | `PetController`, `OwnerController`, `GlobalExceptionHandler`, `API.md` | `01:00`–`02:15` |
| Two-resource vanilla JS CRUD & UI states | `src/main/resources/static/index.html`, `app.js`, `docs/week17/user_guide.md` | `02:15`–`03:45` |
| Security (`BCrypt`, sessions, roles, CSRF, errors) | `SecurityConfig.java`, `AuthController.java`, `docs/week15/security_tests.md` | `03:45`–`05:00` |
| Atomic workflow commit/rollback & concurrency | `VaccinationService.java`, `VaccineRepository.java`, `VaccinationMySqlIntegrationTest.java` | `05:00`–`06:30` |
| MySQL least privilege & restore rehearsal | `infoman1/week18/release/`, `infoman1/week18/evidence/01` & `05` | `06:30`–`08:00` |
| Automated tests, bug fixes & packaged JAR restart | `docs/week18/test_report.md`, `docs/week16/defects.md`, `docs/week18/evidence/` | `08:00`–End |

## 2. Individual Ownership & Known-Limitations Declaration

- **Ownership:** Solo work by **Owen Ezekiel A. Anchola** (`2511003`) across frontend, Spring Boot API/security, automated tests, and MySQL database release.
- **Known Limitations:** Local packaged JAR rehearsal (`http://127.0.0.1:8080/`); wide tables scroll horizontally at `375px` width; zero real secrets or production data in Git.

## 3. Repository & Video Verification Checklist

- [x] `finals` branch created cleanly from `week17`; `.\mvnw.cmd clean verify` passes (`14/14`).
- [x] `docs/week18/submission.md`, `lecture.md`, `test_report.md`, `readiness.md`, and `evidence/` (`01`–`03`) present at branch root/docs.
- [ ] **Pending user recording:** Record unlisted YouTube walkthrough (`<PASTE_UNLISTED_YOUTUBE_URL_HERE>`), test signed-out/private playback + audio/text legibility, then update `<PASTE_UNLISTED_YOUTUBE_URL_HERE>` in `submission.md` & `readiness.md` before final Moodle submission.
