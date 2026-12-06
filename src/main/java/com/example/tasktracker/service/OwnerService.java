package com.example.tasktracker.service;

import com.example.tasktracker.dto.OwnerSummaryDTO;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.Owner;
import com.example.tasktracker.repository.OwnerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public OwnerSummaryDTO toDTO(Owner owner) {
        return new OwnerSummaryDTO(
                owner.getId(),
                owner.getFullName(),
                owner.getPhone(),
                owner.getEmail()
        );
    }

    @Transactional(readOnly = true)
    public Page<OwnerSummaryDTO> findAll(int page, int size) {
        int cappedSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), cappedSize, Sort.by(Sort.Direction.ASC, "id"));
        return ownerRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public OwnerSummaryDTO findById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));
        return toDTO(owner);
    }
}
