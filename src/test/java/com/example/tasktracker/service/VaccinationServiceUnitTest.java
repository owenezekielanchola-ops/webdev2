package com.example.tasktracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.tasktracker.dto.AdministerVaccineRequest;
import com.example.tasktracker.dto.VaccinationRecordDTO;
import com.example.tasktracker.exception.ConflictException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.Owner;
import com.example.tasktracker.model.Pet;
import com.example.tasktracker.model.VaccinationRecord;
import com.example.tasktracker.model.Vaccine;
import com.example.tasktracker.repository.PetRepository;
import com.example.tasktracker.repository.VaccinationRecordRepository;
import com.example.tasktracker.repository.VaccineRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VaccinationServiceUnitTest {

    @Mock
    private VaccineRepository vaccineRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private VaccinationRecordRepository vaccinationRecordRepository;

    @InjectMocks
    private VaccinationService vaccinationService;

    @Test
    void administerVaccine_throwsNotFoundWhenPetMissing() {
        AdministerVaccineRequest req = new AdministerVaccineRequest();
        req.setPetId(999L);
        req.setVaccineId(1L);
        req.setAdministeredDate(LocalDate.of(2026, 12, 1));

        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vaccinationService.administerVaccine(req));
        verify(vaccineRepository, never()).decrementStockIfAvailable(any());
        verify(vaccinationRecordRepository, never()).saveAndFlush(any());
    }

    @Test
    void administerVaccine_throwsConflictWhenNoStockRemains() {
        Owner owner = new Owner("Maria Santos", "09171234501", "maria@example.test");
        Pet pet = new Pet("MC-1001", "Bantay", "Dog", "Aspin", owner);
        pet.setId(1L);

        Vaccine vaccine = new Vaccine("Rabies Guard", "BioPet Labs");
        vaccine.setId(1L);
        vaccine.setStockDoses(0);

        AdministerVaccineRequest req = new AdministerVaccineRequest();
        req.setPetId(1L);
        req.setVaccineId(1L);
        req.setAdministeredDate(LocalDate.of(2026, 12, 1));

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vaccineRepository.findById(1L)).thenReturn(Optional.of(vaccine));
        when(vaccineRepository.decrementStockIfAvailable(1L)).thenReturn(0);

        assertThrows(ConflictException.class, () -> vaccinationService.administerVaccine(req));
        verify(vaccinationRecordRepository, never()).saveAndFlush(any());
    }

    @Test
    void administerVaccine_computesNextDueDateAndSavesWhenStockAvailable() {
        Owner owner = new Owner("Maria Santos", "09171234501", "maria@example.test");
        Pet pet = new Pet("MC-1001", "Bantay", "Dog", "Aspin", owner);
        pet.setId(1L);

        Vaccine before = new Vaccine("Rabies Guard", "BioPet Labs");
        before.setId(1L);
        before.setStockDoses(10);

        Vaccine after = new Vaccine("Rabies Guard", "BioPet Labs");
        after.setId(1L);
        after.setStockDoses(9);

        LocalDate adminDate = LocalDate.of(2026, 12, 1);
        AdministerVaccineRequest req = new AdministerVaccineRequest();
        req.setPetId(1L);
        req.setVaccineId(1L);
        req.setAdministeredDate(adminDate);

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vaccineRepository.findById(1L)).thenReturn(Optional.of(before), Optional.of(after));
        when(vaccineRepository.decrementStockIfAvailable(1L)).thenReturn(1);
        when(vaccinationRecordRepository.saveAndFlush(any(VaccinationRecord.class))).thenAnswer(inv -> {
            VaccinationRecord saved = inv.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        VaccinationRecordDTO result = vaccinationService.administerVaccine(req);

        assertEquals(42L, result.getId());
        assertEquals(LocalDate.of(2027, 12, 1), result.getNextDueDate());
        assertEquals(9, result.getRemainingStockDoses());
        verify(vaccinationRecordRepository).saveAndFlush(any(VaccinationRecord.class));
    }
}
