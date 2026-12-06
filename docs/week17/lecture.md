# WEBDEV2 — Week 17 (F5): Deployment, Documentation and Release

**Name:** Owen Ezekiel A. Anchola  
**Student ID:** 2511003  
**Branch:** `week17` (branched from `week16`)

---

## 1. Deployment & Topology

Serving our vanilla HTML/JS files from Spring Boot's packaged JAR on one origin keeps session cookies, `SameSite=Lax`, and CSRF headers simple without needing wide wildcard CORS. Even though this rehearsal ran locally because no remote host is required, in real deployment TLS would terminate at a reverse proxy with `Secure` cookies (`COOKIE_SECURE=true`, `FORWARD_HEADERS_STRATEGY=framework` in `application-release.properties`) and `vetclinic_app` hidden from public traffic.

---

## 2. Configuration & Database Release Strategy

Secrets never go into Git or JS—`.env.example` only lists variable names like `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and local test-user passwords, while real values come from environment variables at startup. The maintainer installs the exact same `release/` SQL schema used by INFOMAN1 before launching the JAR with `ddl-auto=validate`, so `vetclinic_app` never needs `ALTER` or `DROP`.

---

## 3. UAT & Recovery Analysis

During the packaged JAR UAT on `vetclinic_f5_restore`, all 6 scenarios passed and restarting a fresh `java -jar` instance confirmed `Release Owner Updated`, `ReleasePet`, and `Rabies Guard` `stock_doses = 9` stayed persisted in MySQL (`docs/week17/evidence/02_packaged_jar_uat_and_restart.txt`). One rehearsal finding was that `mysqldump` does not copy MySQL account grants, so re-running `04_access_control.sql` on the restore target is required before starting the JAR; a remaining limitation is horizontal scrolling on wide tables at `375px` mobile width.

---

## 4. Handoff & Documentation Reasoning

For someone else to run this on a clean machine, they need exact Java/MySQL versions, SQL run order, env var names, and packaged `java -jar` commands in `setup.md` rather than guessing IDE settings. Keeping `API.md` synced with auth/CSRF rules (including `/api/health`) and writing `user_guide.md` for both `READER` and `MANAGER` roles makes sure users and maintainers see the exact same system.
