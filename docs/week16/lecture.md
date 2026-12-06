# WEBDEV2 — Week 16 (F4): Tested Feature-Complete Application

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Branch:** `week16` (branched from `week15`)

---

## 1. Test Strategy & Layer Reasoning

Unit tests with Mockito check business rules like out-of-stock errors fast, but mocks can't prove real SQL queries, foreign keys, or rollback. MockMvc tests verify JSON binding, validation, and Spring Security filters, while real MySQL integration tests check constraints and transactions. Finally, browser acceptance tests prove a real user can actually log in, submit forms, and see saved rows after reload (`docs/week16/test_matrix.md`, `test_report.md`).

---

## 2. Transaction & Security Test Validity

Putting `@Transactional` on a rollback integration test would wrap the test in one outer transaction and hide whether `VaccinationService` actually commits or rolls back on its own. Leaving `@Transactional` off the test method lets the service boundary finish, then reads MySQL on a fresh query to prove rollback (`VaccinationMySqlIntegrationTest`). For MockMvc security tests, I kept Spring Security filters active and passed real CSRF tokens (`SecurityMockMvcRequestPostProcessors.csrf()`) so `403` tests prove role blocking, not a missing CSRF header (`ApiSecurityMockMvcTest`).

---

## 3. Root Cause Diagnosis

During testing, passing `?sort=nonExistentField` to `GET /api/pets` threw `PropertyReferenceException` and returned `500` instead of `400`, and sending `" MC-1001 "` bypassed `existsByMicrochipNumber()` because trimming happened too late. Adding an `ALLOWED_SORT_FIELDS` check and trimming `microchipNumber` before the uniqueness query in `PetService` fixed both at the service layer and passed regression tests (`docs/week16/defects.md`).

---

## 4. Configuration & Logging Justification

Automated MySQL tests point to a separate disposable `vetclinic_f4_test` database via `TEST_DB_URL` and environment variables (`application-test.properties`) so tests never touch `vetclinic_f1` or leak secrets in Git. Public error responses return clean JSON messages like `400` or `409` without stack traces, and logs never print passwords, session cookies, or CSRF tokens.
