# WEBDEV2 — Week 17 (F5) Clean Setup & Release Guide

## 1. Prerequisites
- **Java:** JDK `17+` (verified with Java `17` target on OpenJDK `25`)
- **MySQL Server:** `8.0.16+` (verified with MySQL `9.7.2`, InnoDB)
- **Repositories:** `webdev2` (branch `week17`) and `infoman1` (`week17/release/`)

---

## 2. Database Installation (Maintainer Only)
1. Create an empty target database (e.g. `vetclinic_release`) and run `infoman1/week17/release/` scripts in order:
   ```powershell
   mysql -h 127.0.0.1 -P 3307 -u root -p -e "CREATE DATABASE vetclinic_release CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
   mysql -h 127.0.0.1 -P 3307 -u root -p vetclinic_release < ..\infoman1\week17\release\01_schema.sql
   mysql -h 127.0.0.1 -P 3307 -u root -p vetclinic_release < ..\infoman1\week17\release\02_seed.sql
   mysql -h 127.0.0.1 -P 3307 -u root -p vetclinic_release < ..\infoman1\week17\release\03_views.sql
   ```
2. Copy `..\infoman1\week17\release\04_access_control.sql` outside Git, replace `<TARGET_DB>`, `<LOCAL_APP_PASSWORD>`, and `<LOCAL_REPORT_PASSWORD>`, and apply it as `root`. (`vetclinic_app` receives DML only—no `CREATE`/`ALTER`/`DROP`).

---

## 3. Environment Configuration (`.env.example`, No Secrets Committed)
Set these environment variables locally before starting the packaged JAR:

```powershell
$env:SPRING_PROFILES_ACTIVE="release"
$env:SERVER_PORT="8080"
$env:DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_release"
$env:DB_USERNAME="vetclinic_app"
$env:DB_PASSWORD="<local-app-password>"
$env:APP_READER_PASSWORD="<local-reader-password>"
$env:APP_MANAGER_PASSWORD="<local-manager-password>"
$env:COOKIE_SECURE="false"                 # Set true behind HTTPS
$env:FORWARD_HEADERS_STRATEGY="none"       # Set framework behind trusted TLS reverse proxy
```
On first startup, `ClinicUserProvisioner` hashes `APP_READER_PASSWORD` and `APP_MANAGER_PASSWORD` with `BCryptPasswordEncoder` for `staff_reader` (`READER`) and `clinic_manager` (`MANAGER`) if not yet in `clinic_user`.

---

## 4. Clean Build, Packaged Run & Verification

```powershell
# Optional test DB env vars for Maven verify
$env:TEST_DB_URL="jdbc:mysql://127.0.0.1:3307/vetclinic_f4_test"
$env:TEST_DB_USERNAME="vetclinic_app"
$env:TEST_DB_PASSWORD="<local-app-password>"

.\mvnw.cmd clean verify
java -jar target\tasktracker-0.0.1-SNAPSHOT.jar
```

Verify health & UI:
- `GET http://127.0.0.1:8080/api/health` -> `200 OK` (`{"status":"UP","database":"UP"}`)
- Open `http://127.0.0.1:8080/` in a browser.

## 5. Recovery & Backup Reference
See `infoman1/week17/restore_report.md` and `infoman1/week17/setup.md` for `mysqldump --single-transaction --no-tablespaces` export, empty-target import, and post-restore grant re-application.
