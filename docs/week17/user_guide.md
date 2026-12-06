# Veterinary Clinic Portal — User Guide

**URL:** `http://localhost:8080/` (served by Spring Boot)

---

## 1. Roles & Login
- **Sign In:** Enter your clinic username and password at the top **Sign In** panel. Data stays hidden while signed out.
- **`READER` (`staff_reader`):** Can view the Owners table, Pets table, Pet Detail lookup, Vaccines stock table, and Vaccination Records table, and can filter pets by species or page through results. Create/Edit/Delete/Vaccination forms are hidden and blocked (`403`) on the backend.
- **`MANAGER` (`clinic_manager`):** Has full read access plus Create, Full Update (`PUT`), Partial Update (`PATCH`), Delete, and Administer Vaccine permissions.
- **Sign Out:** Click **Sign Out** to end your session cookie and clear protected views.

---

## 2. Supported Screens & Workflows
1. **Pet Owners:**
   - Fill **Full Name**, **Phone** (7–20 chars, unique), and **Email** (valid email, unique), then click **Create Owner**.
   - Click **Edit** on a row to load its values; use **Save Full Update (PUT)** or **Patch Changed Fields (PATCH)**, or **Clear / Cancel** to reset without saving.
   - Click **Delete** and confirm the dialog. Owners with registered pets cannot be deleted (`409 Conflict`).
2. **Pets:**
   - Enter **Microchip Number** (3–50 chars, unique), **Pet Name**, **Species**, optional **Breed**, and select an **Owner** from the dropdown.
   - Use **Filter by species** (`Apply Filter` / `Show All`), **Prev Page / Next Page**, or **Detail Lookup by ID** (`404` shown if ID does not exist).
   - Pets with appointments or vaccination records are protected from deletion (`409 Conflict`).
3. **Administer Vaccine (Atomic Workflow):**
   - Select a **Pet**, a **Vaccine** (showing remaining doses), and **Administered Date**, then click **Administer Vaccine**.
   - The server deducts 1 dose, computes **Next Due Date** (+1 year), and saves the vaccination record atomically. Duplicate `(Pet, Vaccine, Date)` entries or 0-stock vaccines are rejected (`409`) without losing stock.
4. **Known Limitations:** On narrow mobile screens (`375px`), data tables scroll horizontally while forms stack vertically.
