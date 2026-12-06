# WEBDEV2 — Week 16 (F4) Checkpoint

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**WEBDEV2 Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/week16  
**Related INFOMAN1 Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week16

---

## 1. Feature-Complete Checklist

- [x] **Authentication & Roles:** Session cookies, BCrypt hashing, CSRF protection, `READER` & `MANAGER` enforcement (`SecurityConfig`, `AuthController`).
- [x] **Two-Resource CRUD:** `Owner` (`/api/owners`) and `Pet` (`/api/pets`) persisted in MySQL with `400`/`404`/`409`/`204` handling.
- [x] **Atomic Business Workflow:** `POST /api/vaccinations` decrements `vaccine.stock_doses` (`> 0`) and inserts `vaccination_record` inside `@Transactional` (`VaccinationService`).
- [x] **Automated & Browser Verification:** `3` unit tests + `7` API/security MockMvc tests + `2` real MySQL integration tests + `1` context test (`13/13` passed) + `9/9` browser acceptance tests.

---

## 2. Test Configuration & Run Commands (Safe Isolation)

Tests use `src/test/resources/application-test.properties` (`@ActiveProfiles("test")`), which defaults to the disposable `vetclinic_f4_test` database and reads credentials from environment variables (`TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD`). `VaccinationMySqlIntegrationTest` verifies the JDBC URL contains `vetclinic_f4_test` before resetting test rows.

```powershell
$env:TEST_DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_f4_test"
$env:TEST_DB_USERNAME="vetclinic_app"
$env:TEST_DB_PASSWORD="<local-app-password>"
.\mvnw.cmd test
```

---

## 3. Remaining Limitations & Change Log

- **Remaining Limitations:** On narrow `375px` mobile screens, data tables scroll horizontally while forms stack cleanly. Clean database reconstruction, backup/restore, and release packaging are scheduled for **Week 17 (F5)**.
- **Change Log:** Branched `week16` from `week15`; added `spring-boot-starter-security-test`, `application-test.properties`, `VaccinationServiceUnitTest`, `ApiSecurityMockMvcTest`, and `VaccinationMySqlIntegrationTest`; fixed 2 bugs in `PetService`; executed `13/13` Maven tests and `9/9` browser UAT cases; added `docs/week16/`.
