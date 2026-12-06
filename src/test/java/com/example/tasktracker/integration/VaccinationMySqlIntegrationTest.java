package com.example.tasktracker.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.tasktracker.dto.AdministerVaccineRequest;
import com.example.tasktracker.dto.VaccinationRecordDTO;
import com.example.tasktracker.model.Vaccine;
import com.example.tasktracker.repository.VaccinationRecordRepository;
import com.example.tasktracker.repository.VaccineRepository;
import com.example.tasktracker.service.VaccinationService;
import java.sql.Connection;
import java.time.LocalDate;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Real MySQL transaction integration tests against disposable vetclinic_f4_test.
 * Intentionally NOT annotated with @Transactional so each call crosses the real
 * VaccinationService @Transactional proxy boundary and commits/rolls back independently.
 */
@SpringBootTest
@ActiveProfiles("test")
class VaccinationMySqlIntegrationTest {

    @Autowired
    private VaccinationService vaccinationService;

    @Autowired
    private VaccineRepository vaccineRepository;

    @Autowired
    private VaccinationRecordRepository vaccinationRecordRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void resetDisposableTestRows() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            String url = conn.getMetaData().getURL();
            assertTrue(url.contains("vetclinic_f4_test"),
                    "Refusing to mutate non-test database: " + url);
        }
        jdbcTemplate.update("DELETE FROM vaccination_record WHERE id > 3");
        jdbcTemplate.update("UPDATE vaccine SET stock_doses = 10 WHERE id IN (1, 2, 3)");
    }

    @Test
    void administerVaccine_commitsStockDecrementAndRecordTogether() {
        long beforeCount = vaccinationRecordRepository.count();

        AdministerVaccineRequest req = new AdministerVaccineRequest();
        req.setPetId(4L);
        req.setVaccineId(1L);
        req.setAdministeredDate(LocalDate.of(2026, 12, 2));

        VaccinationRecordDTO created = vaccinationService.administerVaccine(req);

        Vaccine reloaded = vaccineRepository.findById(1L).orElseThrow();
        assertEquals(9, reloaded.getStockDoses());
        assertEquals(9, created.getRemainingStockDoses());
        assertEquals(beforeCount + 1, vaccinationRecordRepository.count());
    }

    @Test
    void administerVaccine_duplicatePostWriteFailure_rollsBackStockDecrement() {
        long beforeCount = vaccinationRecordRepository.count();
        int beforeStock = vaccineRepository.findById(1L).orElseThrow().getStockDoses();

        // Seed row 1 already has (pet_id=1, vaccine_id=1, administered_date=2026-10-01).
        // Service decrements stock_doses first, then saveAndFlush hits uk_pet_vaccine_date -> rolls back.
        AdministerVaccineRequest duplicateReq = new AdministerVaccineRequest();
        duplicateReq.setPetId(1L);
        duplicateReq.setVaccineId(1L);
        duplicateReq.setAdministeredDate(LocalDate.of(2026, 10, 1));

        assertThrows(DataIntegrityViolationException.class,
                () -> vaccinationService.administerVaccine(duplicateReq));

        int afterStock = vaccineRepository.findById(1L).orElseThrow().getStockDoses();
        assertEquals(beforeStock, afterStock);
        assertEquals(beforeCount, vaccinationRecordRepository.count());
    }
}
