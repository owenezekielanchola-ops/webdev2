package com.example.tasktracker.controller;

import com.example.tasktracker.dto.CreateOwnerRequest;
import com.example.tasktracker.dto.OwnerSummaryDTO;
import com.example.tasktracker.dto.UpdateOwnerRequest;
import com.example.tasktracker.service.OwnerService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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

    @PostMapping
    public ResponseEntity<OwnerSummaryDTO> create(@Valid @RequestBody CreateOwnerRequest request) {
        OwnerSummaryDTO created = ownerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerSummaryDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateOwnerRequest request) {
        return ResponseEntity.ok(ownerService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<OwnerSummaryDTO> patch(@PathVariable Long id, @Valid @RequestBody UpdateOwnerRequest request) {
        return ResponseEntity.ok(ownerService.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ownerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
