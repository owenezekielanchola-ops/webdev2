# WEBDEV2 — Week 16 (F4) Test Execution Report

- **Branch Tested:** `week16`
- **Date:** `2026-12-06`
- **Environment:** Java `17.0.16` (OpenJDK `25`), Spring Boot `4.1.2`, MySQL `9.7.2` (`vetclinic_f4_test` disposable database via `application-test.properties`)
- **Command Executed:** `.\mvnw.cmd test`

## 1. Automated Suite Summary (`evidence/01_maven_test_output.txt`)

- **Total Tests Run:** `13`
- **Failures:** `0`
- **Errors:** `0`
- **Skipped:** `0`
- **Breakdown:**
  - `ApiSecurityMockMvcTest`: `7` passed (`401`, `403` role, `403` CSRF, `400` validation, `400` invalid sort, `409` padded microchip, `201`/`204` CRUD)
  - `VaccinationMySqlIntegrationTest`: `2` passed (MySQL commit `10 -> 9` + record insert; duplicate post-write failure `ERROR 1062` rollback restoring `10`)
  - `VaccinationServiceUnitTest`: `3` passed (Mockito isolated service rules)
  - `TasktrackerApplicationTests`: `1` passed (`contextLoads` against `vetclinic_f4_test` with `ddl-auto=validate`)

## 2. Browser Acceptance Summary (`evidence/02_browser_uat_results.txt`)

- **Executed Scenarios:** `9 / 9` Passed against `http://localhost:8080/`
- **Console / Network Check:** `0` JavaScript console errors; only intentional negative-test `404`/`409` responses observed.
- **Regression Summary:** Both defects repaired in `PetService` (`ALLOWED_SORT_FIELDS` and pre-trim microchip uniqueness check) passed automated MockMvc regression tests and full browser UAT.
