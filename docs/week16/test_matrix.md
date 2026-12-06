# WEBDEV2 — Week 16 (F4) Test Matrix

**Branch:** `week16`  
**Counts:** 3 Service Unit Tests + 7 API/Security MockMvc Tests + 2 Real MySQL Integration Tests + 1 Context Load + 9 Browser Acceptance Cases (`22` total checks)

## 1. Automated Service Unit Tests (`VaccinationServiceUnitTest`)

| ID | Test Method | Expected / Verified Assertion | Evidence |
|---|---|---|---|
| UT-01 | `administerVaccine_throwsNotFoundWhenPetMissing` | Throws `ResourceNotFoundException`; never decrements stock or saves record | `evidence/01_maven_test_output.txt` |
| UT-02 | `administerVaccine_throwsConflictWhenNoStockRemains` | Throws `ConflictException` when `decrementStockIfAvailable` returns `0`; never calls `saveAndFlush` | `evidence/01_maven_test_output.txt` |
| UT-03 | `administerVaccine_computesNextDueDateAndSavesWhenStockAvailable` | Computes `nextDueDate = +1 year` (`2027-12-01`), returns `remainingStockDoses = 9` | `evidence/01_maven_test_output.txt` |

## 2. Automated API / Security MockMvc Tests (`ApiSecurityMockMvcTest`)

| ID | Test Method | Security Context & Expected Result | Evidence |
|---|---|---|---|
| API-01 | `anonymousGetPets_returns401` | Anonymous `GET /api/pets` -> `401` JSON | `evidence/01_maven_test_output.txt` |
| API-02 | `readerPostOwnerWithValidCsrf_returns403` | `READER` + `csrf()` `POST /api/owners` -> `403` role denial | `evidence/01_maven_test_output.txt` |
| API-03 | `managerPostOwnerWithoutCsrf_returns403` | `MANAGER` without CSRF `POST /api/owners` -> `403` (`"Invalid or missing CSRF token"`) | `evidence/01_maven_test_output.txt` |
| API-04 | `managerPostOwnerInvalidPayload_returns400FieldErrors` | `MANAGER` + `csrf()` blank fields -> `400` with `errors[]` | `evidence/01_maven_test_output.txt` |
| API-05 | `managerGetPetsInvalidSortField_returns400` | `MANAGER` `?sort=nonExistentField` -> `400` (Defect 1 regression) | `evidence/01_maven_test_output.txt` |
| API-06 | `managerCreatePetWithPaddedDuplicateMicrochip_returns409Duplicate` | `MANAGER` + `csrf()` `" MC-1001 "` -> `409` `"Microchip number already exists: MC-1001"` (Defect 2 regression) | `evidence/01_maven_test_output.txt` |
| API-07 | `managerCreateAndDeleteOwner_persistsAndDeletes204` | `MANAGER` + `csrf()` `POST` (`201`) -> `DELETE` (`204`) | `evidence/01_maven_test_output.txt` |

## 3. Real MySQL Integration Tests (`VaccinationMySqlIntegrationTest` on `vetclinic_f4_test`)

| ID | Test Method | Expected & Verified MySQL Outcome | Evidence |
|---|---|---|---|
| IT-01 | `administerVaccine_commitsStockDecrementAndRecordTogether` | `vaccine` `id=1` `stock_doses` `10 -> 9` and `vaccination_record` count `+1` committed | `evidence/01_maven_test_output.txt` |
| IT-02 | `administerVaccine_duplicatePostWriteFailure_rollsBackStockDecrement` | Post-write `uk_pet_vaccine_date` `ERROR 1062` throws `DataIntegrityViolationException`; `stock_doses` stays `10` and count unchanged | `evidence/01_maven_test_output.txt` |

## 4. Browser Acceptance Tests (`02_browser_uat_results.txt`)

| ID | Scenario | Expected & Actual UI Result | Evidence |
|---|---|---|---|
| UAT-01 | Signed-out landing state | Sign In form visible; `#clinicContent` hidden | `evidence/02_browser_uat_results.txt` |
| UAT-02 | `READER` login, list, filter & detail (`1` / `999`) | Forms hidden; `Dog` filter shows 2 rows; ID `1` -> `200`, ID `999` -> `404` | `evidence/02_browser_uat_results.txt` |
| UAT-03 | Logout & `MANAGER` login | Sign Out resets UI; `MANAGER` unlocks forms & row buttons | `evidence/02_browser_uat_results.txt` |
| UAT-04 | Invalid Owner form & Clear/Cancel | Error message shown; `"TestOnly"` preserved until Clear clicked | `evidence/02_browser_uat_results.txt` |
| UAT-05 | Create Owner & dropdown refresh | Owner `#6` created (`201`) and added to `#petOwnerSelect` | `evidence/02_browser_uat_results.txt` |
| UAT-06 | Create/Edit Pet + full browser reload | Pet `#5` updated to `Kiko Updated` (`PUT`); persisted after reload | `evidence/02_browser_uat_results.txt` |
| UAT-07 | Delete guard (`409`) & clean delete (`204`) + reload | Deleting Owner `#1` blocked (`409`); deleting `#5` & `#6` (`204`) persisted after reload | `evidence/02_browser_uat_results.txt` |
| UAT-08 | Atomic vaccine workflow + duplicate failure | Muning vaccination `201` (`9 -> 8`); duplicate Bantay `409` (stock stayed `8`) | `evidence/02_browser_uat_results.txt` |
| UAT-09 | `375x812` small viewport & keyboard `Tab`/`Enter` | Forms stacked at `328px`; `Tab`/`Enter` worked; `0` console errors | `evidence/02_browser_uat_results.txt` |
