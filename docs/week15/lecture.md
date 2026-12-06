# WEBDEV2 — Week 15 (F3): Authentication and Authorization

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Branch:** `week15` (branched from `week14`)

---

## 1. Identity, Roles and Ownership

### Application Permission Matrix

| Role | `GET /api/auth/csrf`, `/api/auth/me` | `GET /api/pets`, `/api/owners`, `/api/vaccines`, `/api/vaccinations` | `POST /api/pets`, `/api/owners`, `/api/vaccinations` | `PUT`, `PATCH`, `DELETE` on `/api/pets`, `/api/owners` |
|---|---|---|---|---|
| Anonymous | Permitted | `401 Unauthorized` | `401` (or `403` missing CSRF) | `401` (or `403` missing CSRF) |
| `READER` (`staff_reader`) | Permitted | Permitted (`200`) | `403 Forbidden` | `403 Forbidden` |
| `MANAGER` (`clinic_manager`) | Permitted | Permitted (`200`) | Permitted (`201`) | Permitted (`200` / `204`) |

Authentication checks who you are when you log in, while authorization checks whether your role lets you run an endpoint. In our clinic app, `READER` can only call `GET` endpoints to view pets, owners, and vaccinations, while `MANAGER` can also create, edit, delete, and administer vaccines. Even if someone edits the HTML or sends a direct `fetch` or `curl` request, Spring Security blocks unauthorized writes with `403 Forbidden`.

---

## 2. Authentication, Password Encoding & User Creation

I chose Spring Security server-side sessions with an `HttpOnly` cookie served from the same `8080` origin so JS never stores passwords or tokens in `localStorage`. Passwords are stored in `clinic_user` using `BCryptPasswordEncoder` so hashes are salted and one-way, and DTOs never return password hashes. Instead of public sign-up where anyone could pick `MANAGER`, local test accounts are provisioned safely via a script (`ClinicUserProvisioner`) using local environment variables (`APP_READER_PASSWORD`, `APP_MANAGER_PASSWORD`).

---

## 3. CSRF, CORS & Sessions

### Security Configuration Summary (`SecurityConfig.java`)
- Uses `HttpSessionSecurityContextRepository` + `HttpSessionCsrfTokenRepository` with `CsrfTokenRequestAttributeHandler`.
- Permits static assets (`/`, `/index.html`, `/app.js`), `/api/auth/csrf`, `/api/auth/me`, and `POST /api/auth/login`.
- Enforces `hasAnyRole("READER", "MANAGER")` on domain `GET`s and `hasRole("MANAGER")` on all mutating methods.
- Returns JSON `ErrorResponse` via custom `authenticationEntryPoint` (`401`) and `accessDeniedHandler` (`403`, distinguishing `CsrfException` from role denial).

CORS decides which browser origins may read API responses, while CSRF stops a third-party site from abusing a user's active session cookie on state-changing requests. Because our app uses session cookies, every `POST`, `PUT`, `PATCH`, and `DELETE` (plus login/logout) requires a fresh `X-CSRF-TOKEN` loaded in memory from `/api/auth/csrf` and refreshed after login or logout. On `401` or `403`, our handlers return clean JSON instead of redirecting `fetch` to an HTML login page.

---

## 4. Test Diagnosis (`401`, `403`, and CSRF)

During testing, anonymous `GET /api/pets` and post-logout requests returned `401` (`"Authentication required"`), while `READER` calling `POST /api/owners` with a valid CSRF token returned `403` (`"Forbidden: insufficient permissions"`) and left the MySQL `owner` count at `4`. Calling `POST /api/owners` as `MANAGER` without `X-CSRF-TOKEN` returned `403` (`"Invalid or missing CSRF token"`), proving CSRF vs role enforcement clearly, and `MANAGER` mutations with valid CSRF succeeded (`201`/`204`) (`docs/week15/evidence/01_security_matrix_results.txt`).
