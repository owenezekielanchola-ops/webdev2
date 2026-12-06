# WEBDEV2 — Week 15 (F3) Checkpoint

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**WEBDEV2 Branch:** https://github.com/owenezekielanchola-ops/webdev2/tree/week15  
**Related INFOMAN1 Access Control Folder:** https://github.com/owenezekielanchola-ops/infoman1/tree/main/week15

---

## 1. Setup & Local Account Provisioning (No Secrets Committed)

1. Apply INFOMAN1 `week15/migration_f3.sql` and a local copy of `week15/access_control.sql` (substituting `<LOCAL_APP_PASSWORD>` and `<LOCAL_REPORT_PASSWORD>` outside Git) on MySQL `9.7.2`.
2. Switch to `week15` and set local environment variables (see `.env.example` for placeholder names):
   ```powershell
   git switch week15
   $env:DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_f1"
   $env:DB_USERNAME="vetclinic_app"
   $env:DB_PASSWORD="<local-app-password>"
   $env:APP_READER_PASSWORD="<local-reader-password>"
   $env:APP_MANAGER_PASSWORD="<local-manager-password>"
   ```
3. Run tests and start the server (`ClinicUserProvisioner` inserts `staff_reader` and `clinic_manager` into `clinic_user` with `BCryptPasswordEncoder` hashes if missing):
   ```powershell
   .\mvnw.cmd test
   .\mvnw.cmd spring-boot:run
   ```
4. Open `http://localhost:8080/` and sign in.

---

## 2. Changed API Contract & Evidence Map

- **New Auth Endpoints (`/api/auth`):**
  - `GET /api/auth/csrf` (`200`, returns `{ headerName, parameterName, token }`)
  - `GET /api/auth/me` (`200`, returns `{ authenticated, username, role }`)
  - `POST /api/auth/login` (requires `X-CSRF-TOKEN`; `200` on valid credentials, `401` JSON on invalid password)
  - `POST /api/auth/logout` (requires `X-CSRF-TOKEN`; invalidates HTTP session, returns `200`)
- **Protected Domain Endpoints:** All `GET` endpoints on `/api/pets`, `/api/owners`, `/api/vaccines`, `/api/vaccinations` require `READER` or `MANAGER`; all `POST`/`PUT`/`PATCH`/`DELETE` mutations require `MANAGER` + valid `X-CSRF-TOKEN`.
- **Evidence:** `docs/week15/security_tests.md` and `docs/week15/evidence/01_security_matrix_results.txt`.

---

## 3. Known Defects & Change Log

- **Known Defects / Next Week:** Full automated regression/security test matrix and browser acceptance tests are scheduled for **Week 16 (F4)**.
- **Change Log:** Branched `week15` from `week14`; added `spring-boot-starter-security`, `ClinicUser`, `ClinicUserRepository`, `ClinicUserDetailsService`, `ClinicUserProvisioner`, `SecurityConfig`, `AuthController`, `LoginRequest`, `CurrentUserDTO`, updated `app.js`/`index.html` for session login/logout/CSRF/role-aware UI, updated `API.md` and `.env.example`, and added `docs/week15/` evidence.
