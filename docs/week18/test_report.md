# WEBDEV2 — Week 18 Final Test & Acceptance Report

- **Tested Branch:** `finals` (branched from `week17`)
- **Date:** `2026-12-06`
- **Environment:** Java `17.0.16` (OpenJDK `25`), Spring Boot `4.1.2`, MySQL `9.7.2`
- **Automated Build & Test Command:** `.\mvnw.cmd clean verify` (against disposable `vetclinic_f4_test`)

---

## 1. Automated Suite Results (`evidence/01_final_clean_verify.txt`)

| Test Suite | Executed | Failures | Errors | Skipped | Focus |
|---|---|---|---|---|---|
| `ApiSecurityMockMvcTest` | `8` | `0` | `0` | `0` | `/api/health`, `401`, `403` role, `403` CSRF, `400` validation & invalid sort, `409` padded microchip, `201`/`204` CRUD |
| `VaccinationMySqlIntegrationTest` | `2` | `0` | `0` | `0` | Real MySQL commit (`10 -> 9`) & duplicate post-write rollback (`10`) |
| `VaccinationServiceUnitTest` | `3` | `0` | `0` | `0` | Isolated Mockito service rules & `nextDueDate` calculation |
| `TasktrackerApplicationTests` | `1` | `0` | `0` | `0` | Spring context load + `ddl-auto=validate` |
| **Total** | **`14`** | **`0`** | **`0`** | **`0`** | **`BUILD SUCCESS` (`target/tasktracker-0.0.1-SNAPSHOT.jar`)** |

---

## 2. Browser & Packaged JAR Acceptance Results

- **Live Browser UAT (`evidence/02_browser_uat_results.txt`):** `9 / 9` scenarios passed (`0` console errors): signed-out gating, `READER` read-only UI, `MANAGER` CRUD + reload persistence, invalid form preservation, `409` delete guard & `204` delete, atomic vaccine commit + duplicate rollback, `375x812` viewport & keyboard `Tab`/`Enter`.
- **Packaged JAR Release UAT (`evidence/03_packaged_jar_uat_and_restart.txt`):** `6 / 6` scenarios passed against restored `vetclinic_f5_restore` as `vetclinic_app`, including stop/restart JAR persistence verification.

---

## 3. Remaining Limitations

- Local packaged JAR rehearsal (`http://127.0.0.1:8080/`); remote hosting omitted, with TLS reverse-proxy config ready in `application-release.properties`.
- Data tables scroll horizontally on `375px` mobile screens while forms stack cleanly.
