package com.example.tasktracker.controller;

import com.example.tasktracker.dto.OwnerSummaryDTO;
import com.example.tasktracker.service.OwnerService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public Page<OwnerSummaryDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ownerService.findAll(page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerSummaryDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ownerService.findById(id));
    }
}
