package com.example.tasktracker.controller;

import com.example.tasktracker.dto.AdministerVaccineRequest;
import com.example.tasktracker.dto.VaccinationRecordDTO;
import com.example.tasktracker.service.VaccinationService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/vaccinations")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @GetMapping
    public List<VaccinationRecordDTO> getAll() {
        return vaccinationService.findAllRecords();
    }

    @PostMapping
    public ResponseEntity<VaccinationRecordDTO> administer(@Valid @RequestBody AdministerVaccineRequest request) {
        VaccinationRecordDTO created = vaccinationService.administerVaccine(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
