# WEBDEV2 — Week 17 (F5) Release UAT Report

- **Packaged Artifact Tested:** `target/tasktracker-0.0.1-SNAPSHOT.jar` (`java -jar`, profile `release`)
- **Database Target:** Restored `vetclinic_f5_restore` (connected as restricted `vetclinic_app`, MySQL `9.7.2`)
- **Evidence Logs:** `docs/week17/evidence/01_clean_verify_build.txt` and `docs/week17/evidence/02_packaged_jar_uat_and_restart.txt`

| # | Release Scenario | Expected Result | Actual Result | Pass/Fail |
|---|---|---|---|---|
| 1 | Health, UI, anonymous denial & login | `/api/health` `200`, `/` HTML `200`, anonymous `/api/pets` `401`, `MANAGER` login `200` | Exact match (`{"database":"UP","status":"UP"}`, `401`, `200`) | PASS |
| 2 | Authorized `MANAGER` CRUD | Create Owner `201`, `PUT` Owner `200`, Create Pet `201` | Owner `#5` & Pet `#6` (`MC-REL1`) persisted | PASS |
| 3 | Read-only `READER` denial | `staff_reader` `POST /api/owners` with valid CSRF -> `403` | `403` (`"Forbidden: insufficient permissions"`) | PASS |
| 4 | Species filter, pagination & delete policy | `?species=Dog` `200` (3 rows); `DELETE` Owner `#5` (has pet) -> `409` | Returned 3 Dogs; `DELETE` returned `409 Conflict` | PASS |
| 5 | Atomic vaccine commit & duplicate rollback | `POST /api/vaccinations` `201` (`10 -> 9`); duplicate `409` leaves `9` | `201` (`stock_doses = 9`); duplicate `409` left MySQL `stock_doses = 9` | PASS |
| 6 | Logout & packaged JAR stop/restart persistence | Logout `200` -> `401`; stop JAR, start new JAR -> data still present | Post-logout `401`; JAR instance 2 read `#5`, `#6`, and `stockDoses: 9` | PASS |
