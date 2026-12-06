# WEBDEV2 — Week 15 (F3) Security Test Matrix

**Branch:** `week15`  
**Database:** MySQL `9.7.2` (`vetclinic_f1`, connected as restricted user `vetclinic_app`)  
**Evidence Log:** `docs/week15/evidence/01_security_matrix_results.txt`

*(All passwords, BCrypt hashes, and `JSESSIONID` cookies are redacted.)*

| # | Scenario | Identity / Role & CSRF Context | Request | Expected | Actual Result | DB Impact |
|---|---|---|---|---|---|---|
| 1 | Anonymous protected read denied | Anonymous (no session) | `GET /api/pets` | `401` JSON | `401` (`"Authentication required"`) | Read blocked |
| 2 | Valid login succeeds | `staff_reader` (`READER`) & `clinic_manager` (`MANAGER`) with valid `X-CSRF-TOKEN` | `POST /api/auth/login` | `200` + session cookie | `200` (`authenticated: true`, role returned, no password hash) | Session created |
| 3 | Invalid password denied | `staff_reader` with wrong password + valid `X-CSRF-TOKEN` | `POST /api/auth/login` | `401` JSON | `401` (`"Invalid username or password"`) | No session |
| 4 | `READER` permitted read | `staff_reader` (`READER`) session | `GET /api/pets?page=0&size=5` | `200` JSON | `200` with 4 seeded pets | Read allowed |
| 5 | `READER` mutation blocked | `staff_reader` (`READER`) session + **valid** `X-CSRF-TOKEN` | `POST /api/owners` | `403` JSON | `403` (`"Forbidden: insufficient permissions"`) | `owner` count stayed `4` |
| 6 | `MANAGER` mutation succeeds | `clinic_manager` (`MANAGER`) session + **valid** `X-CSRF-TOKEN` | `POST /api/owners` then `DELETE /api/owners/8` | `201` then `204` | `201` (`id=8`, count `5`), then `204` (count `4`) | Persisted & cleaned up |
| 7 | Missing CSRF mutation denied | `clinic_manager` (`MANAGER`) session, **no** `X-CSRF-TOKEN` | `POST /api/owners` | `403` CSRF JSON | `403` (`"Invalid or missing CSRF token"`) | `owner` count stayed `4` |
| 8 | Logout invalidates session | `clinic_manager` calls logout with CSRF -> retries protected GET | `POST /api/auth/logout` -> `GET /api/pets` | `200` then `401` | Logout `200` (`authenticated: false`); post-logout `GET` `401` | Session destroyed |
