package com.example.tasktracker.dto;

import java.time.LocalDate;

public class VaccinationRecordDTO {

    private Long id;
    private Long petId;
    private String petName;
    private Long vaccineId;
    private String vaccineName;
    private LocalDate administeredDate;
    private LocalDate nextDueDate;
    private Integer remainingStockDoses;

    public VaccinationRecordDTO() {
    }

    public VaccinationRecordDTO(
            Long id,
            Long petId,
            String petName,
            Long vaccineId,
            String vaccineName,
            LocalDate administeredDate,
            LocalDate nextDueDate,
            Integer remainingStockDoses) {
        this.id = id;
        this.petId = petId;
        this.petName = petName;
        this.vaccineId = vaccineId;
        this.vaccineName = vaccineName;
        this.administeredDate = administeredDate;
        this.nextDueDate = nextDueDate;
        this.remainingStockDoses = remainingStockDoses;
    }

    public Long getId() {
        return id;
    }

    public Long getPetId() {
        return petId;
    }

    public String getPetName() {
        return petName;
    }

    public Long getVaccineId() {
        return vaccineId;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public LocalDate getAdministeredDate() {
        return administeredDate;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public Integer getRemainingStockDoses() {
        return remainingStockDoses;
    }
}
