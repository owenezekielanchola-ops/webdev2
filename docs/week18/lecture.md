# WEBDEV2 — Week 18 Final Examination: Architecture & Technical Defense

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Final Branch:** `finals` (branched from `week17`)  
**Walkthrough Video:** https://youtu.be/D6BiIYKvztw (`12:40`, Unlisted)

---

## 1. Architecture and Interface (`1:07`–`2:28`, `2:28`–`6:33`)

A browser request flows from vanilla HTML/JS (`app.js` `request()` helper) via JSON over HTTP to Spring Boot controllers (`PetController`, `OwnerController`, `VaccinationController`), into services that map entities to DTOs, and through Spring Data JPA to MySQL. Returning DTOs avoids Hibernate lazy-loading errors, `GET /api/pets` uses paged `content`, `PUT` replaces full records while `PATCH` updates only changed fields, and `GlobalExceptionHandler` returns clean JSON for `400`, `401`, `403`, `404`, and `409`.

---

## 2. Security (`9:53`–`11:16`)

Login uses Spring Security server-side `HttpOnly` sessions and `BCryptPasswordEncoder` hashes stored in `clinic_user`—passwords and hashes never enter DTOs or `localStorage` (`SecurityConfig.java`, `AuthController.java`). `READER` can only call `GET` endpoints while `MANAGER` can mutate, enforced on direct API calls by `SecurityConfig`, and every state-changing request requires an in-memory `X-CSRF-TOKEN` refreshed after login and logout. Database permissions are handled separately by the restricted `vetclinic_app` MySQL account.

---

## 3. Business Logic and Transaction (`7:42`–`9:53`)

The frontend sends one `POST /api/vaccinations` call to the backend, where `VaccinationService.administerVaccine()` owns the `@Transactional` boundary, computes `nextDueDate` (`+1` year) on the server, and guards stock with an atomic conditional update (`stock_doses > 0`). If the second write fails on duplicate `(pet, vaccine, date)`, the runtime exception rolls back the stock deduction so MySQL never stores a partial change (`VaccinationMySqlIntegrationTest.java`).

---

## 4. Testing, Troubleshooting and Deployment (`11:16`–`12:15`)

I tested across four layers: Mockito unit tests for fast rules, MockMvc with active security filters and CSRF for API contracts, non-`@Transactional` MySQL integration tests on disposable `vetclinic_f4_test` for real rollback proof, and 9 browser acceptance tests. I fixed two real bugs in `PetService` (invalid `sort` returning `500` -> `400`, and late microchip trimming), then verified the packaged `tasktracker-0.0.1-SNAPSHOT.jar` with `mvnw clean verify` (`14/14`) and a JAR stop/restart persistence test (`docs/week18/test_report.md`).

---

## 5. Personal Involvement and Compromise (`0:00`–`0:23`, `12:15`–`12:40`)

I built and tested the full stack individually. My main architecture tradeoff was serving the vanilla JS frontend from Spring Boot on the same origin (`8080`) instead of a separate frontend server—this kept session cookies and CSRF much simpler and avoided broad CORS, while still keeping frontend HTML/JS cleanly decoupled from REST controllers.
