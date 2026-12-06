package com.example.tasktracker.service;

import com.example.tasktracker.dto.AdministerVaccineRequest;
import com.example.tasktracker.dto.VaccinationRecordDTO;
import com.example.tasktracker.dto.VaccineSummaryDTO;
import com.example.tasktracker.exception.ConflictException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.Pet;
import com.example.tasktracker.model.VaccinationRecord;
import com.example.tasktracker.model.Vaccine;
import com.example.tasktracker.repository.PetRepository;
import com.example.tasktracker.repository.VaccinationRecordRepository;
import com.example.tasktracker.repository.VaccineRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VaccinationService {

    private final VaccineRepository vaccineRepository;
    private final PetRepository petRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;

    public VaccinationService(
            VaccineRepository vaccineRepository,
            PetRepository petRepository,
            VaccinationRecordRepository vaccinationRecordRepository) {
        this.vaccineRepository = vaccineRepository;
        this.petRepository = petRepository;
        this.vaccinationRecordRepository = vaccinationRecordRepository;
    }

    @Transactional(readOnly = true)
    public List<VaccineSummaryDTO> findAllVaccines() {
        return vaccineRepository.findAllByOrderByIdAsc().stream()
                .map(v -> new VaccineSummaryDTO(v.getId(), v.getName(), v.getManufacturer(), v.getStockDoses()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VaccinationRecordDTO> findAllRecords() {
        return vaccinationRecordRepository.findAllByOrderByIdDesc().stream()
                .map(r -> new VaccinationRecordDTO(
                        r.getId(),
                        r.getPet().getId(),
                        r.getPet().getName(),
                        r.getVaccine().getId(),
                        r.getVaccine().getName(),
                        r.getAdministeredDate(),
                        r.getNextDueDate(),
                        r.getVaccine().getStockDoses()
                ))
                .toList();
    }

    /**
     * Atomic workflow:
     * 1. Conditional stock update (stock_doses > 0) prevents negative stock and concurrent double-use.
     * 2. Server computes nextDueDate (+1 year) and inserts VaccinationRecord.
     * Any constraint failure (e.g., duplicate pet+vaccine+date) throws an unchecked exception
     * so Spring rolls back the vaccine stock decrement automatically.
     */
    @Transactional
    public VaccinationRecordDTO administerVaccine(AdministerVaccineRequest request) {
        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + request.getPetId()));
        Vaccine vaccine = vaccineRepository.findById(request.getVaccineId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaccine not found with id: " + request.getVaccineId()));

        int updatedRows = vaccineRepository.decrementStockIfAvailable(vaccine.getId());
        if (updatedRows != 1) {
            throw new ConflictException("No stock doses remaining for vaccine: " + vaccine.getName());
        }

        LocalDate administeredDate = request.getAdministeredDate();
        LocalDate nextDueDate = administeredDate.plusYears(1);

        VaccinationRecord record = new VaccinationRecord(administeredDate, nextDueDate, pet, vaccine);
        VaccinationRecord saved = vaccinationRecordRepository.saveAndFlush(record);

        Vaccine refreshed = vaccineRepository.findById(vaccine.getId()).orElse(vaccine);
        return new VaccinationRecordDTO(
                saved.getId(),
                pet.getId(),
                pet.getName(),
                vaccine.getId(),
                vaccine.getName(),
                saved.getAdministeredDate(),
                saved.getNextDueDate(),
                refreshed.getStockDoses()
        );
    }
}
