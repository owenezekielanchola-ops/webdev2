package com.example.tasktracker.controller;

import com.example.tasktracker.dto.VaccineSummaryDTO;
import com.example.tasktracker.service.VaccinationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vaccines")
public class VaccineController {

    private final VaccinationService vaccinationService;

    public VaccineController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @GetMapping
    public List<VaccineSummaryDTO> getAll() {
        return vaccinationService.findAllVaccines();
    }
}
