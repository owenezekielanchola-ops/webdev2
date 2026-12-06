# WEBDEV2 — Week 16 (F4) Defects & Fixes

## Defect 1: Invalid `sort` Query Parameter Returned `500` Instead of `400`
- **Reproduction:** `GET /api/pets?sort=nonExistentField` as authenticated user.
- **Expected vs Actual:** Expected `400 Bad Request`. Actual threw `PropertyReferenceException`, caught by `GlobalExceptionHandler.handleGeneric()` as `500 Internal Server Error`.
- **Root Cause:** `PetService.findAll()` passed unvalidated `sortField` directly to `Sort.by(dir, sortField)`.
- **Responsible Fix (`src/main/java/com/example/tasktracker/service/PetService.java`):** Added `ALLOWED_SORT_FIELDS` (`id`, `microchipNumber`, `name`, `species`, `breed`) and threw `ResponseStatusException(HttpStatus.BAD_REQUEST, ...)`.
- **Retest:** `ApiSecurityMockMvcTest.managerGetPetsInvalidSortField_returns400` passed (`400 Bad Request`).

## Defect 2: Whitespace-Padded `microchipNumber` Bypassed Service Duplicate Check
- **Reproduction:** `POST /api/pets` with `"microchipNumber": " MC-1001 "`.
- **Expected vs Actual:** Expected `409` `"Microchip number already exists: MC-1001"`. Actual returned `false` from `existsByMicrochipNumber(" MC-1001 ")`, trimmed afterward, and hit MySQL `uk_pet_microchip` with a generic `DataIntegrityViolationException` message.
- **Root Cause:** `PetService.create()`, `update()`, and `patch()` called `.trim()` after the repository uniqueness check instead of before.
- **Responsible Fix (`src/main/java/com/example/tasktracker/service/PetService.java`):** Trimmed `microchipNumber` before calling `existsByMicrochipNumber` / `existsByMicrochipNumberAndIdNot`.
- **Retest:** `ApiSecurityMockMvcTest.managerCreatePetWithPaddedDuplicateMicrochip_returns409Duplicate` passed (`409` with exact microchip message).
