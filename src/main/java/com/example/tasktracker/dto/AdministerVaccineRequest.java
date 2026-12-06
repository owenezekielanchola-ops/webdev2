package com.example.tasktracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AdministerVaccineRequest {

    @NotNull(message = "Pet is required")
    @Min(value = 1, message = "Pet ID must be at least 1")
    private Long petId;

    @NotNull(message = "Vaccine is required")
    @Min(value = 1, message = "Vaccine ID must be at least 1")
    private Long vaccineId;

    @NotNull(message = "Administered date is required")
    private LocalDate administeredDate;

    public AdministerVaccineRequest() {
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }

    public Long getVaccineId() {
        return vaccineId;
    }

    public void setVaccineId(Long vaccineId) {
        this.vaccineId = vaccineId;
    }

    public LocalDate getAdministeredDate() {
        return administeredDate;
    }

    public void setAdministeredDate(LocalDate administeredDate) {
        this.administeredDate = administeredDate;
    }
}
