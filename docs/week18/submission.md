# WEBDEV2 — Week 18 Final Examination Submission

- **Student / Contributor:** Owen Ezekiel A. Anchola (Student ID: `2511003`, solo project)
- **WEBDEV2 Repository & Final Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/finals (Spring Boot + vanilla JS app at branch root `/`)
- **Related INFOMAN1 Final Release Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week18
- **Unlisted YouTube Walkthrough URL:** `<PASTE_UNLISTED_YOUTUBE_URL_HERE>`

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

| Timestamp | Chapter | Covered Code / Behavior |
|---|---|---|
| `00:00` | Project, Release & Topology | `finals` branch, `infoman1/week18/`, packaged JAR & `.env.example` |
| `01:00` | Full-Stack Architecture & ERD | `index.html`/`app.js` -> `Controller` -> `Service` -> `Repository` -> MySQL |
| `02:15` | Authenticated Browser CRUD | `clinic_manager` login, Owner & Pet Create/Read/`PUT`/`PATCH`/Delete + reload |
| `03:45` | Negative, Security & CSRF Cases | `400`, `404`, `409`, anonymous `401`, `READER` `403`, missing CSRF `403`, logout `401` |
| `05:00` | Business Integrity & Savepoints | `POST /api/vaccinations` commit (`10 -> 9`) + duplicate `409` rollback; `transactions.sql` |
| `06:30` | Least Privilege & Restore Proof | `vetclinic_app`, `vetclinic_report` `GRANT`/`REVOKE`, `vetclinic_f5_restore` connection |
| `08:00` | Automated Tests, Defects & Release | `mvnw clean verify` (`14/14`), `PetService` bug fixes, packaged JAR restart persistence |

---

## 3. Known Limitations

- Verified as a local packaged JAR release (`http://127.0.0.1:8080/`); remote cloud hosting was omitted (TLS reverse-proxy settings are documented in `src/main/resources/application-release.properties`).
- On narrow `375px` mobile viewports, wide data tables scroll horizontally while forms stack cleanly.
