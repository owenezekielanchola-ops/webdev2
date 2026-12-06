package com.example.tasktracker.service;

import com.example.tasktracker.dto.CreateOwnerRequest;
import com.example.tasktracker.dto.OwnerSummaryDTO;
import com.example.tasktracker.dto.UpdateOwnerRequest;
import com.example.tasktracker.exception.ConflictException;
import com.example.tasktracker.exception.DuplicateResourceException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.Owner;
import com.example.tasktracker.repository.OwnerRepository;
import com.example.tasktracker.repository.PetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final PetRepository petRepository;

    public OwnerService(OwnerRepository ownerRepository, PetRepository petRepository) {
        this.ownerRepository = ownerRepository;
        this.petRepository = petRepository;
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

    @Transactional
    public OwnerSummaryDTO create(CreateOwnerRequest request) {
        String phone = request.getPhone().trim();
        String email = request.getEmail().trim();
        if (ownerRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Phone number already exists: " + phone);
        }
        if (ownerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        Owner owner = new Owner(request.getFullName().trim(), phone, email);
        return toDTO(ownerRepository.save(owner));
    }

    @Transactional
    public OwnerSummaryDTO update(Long id, UpdateOwnerRequest request) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));
        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName is required");
        }
        if (request.getPhone() == null || request.getPhone().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        }
        String phone = request.getPhone().trim();
        String email = request.getEmail().trim();
        if (ownerRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new DuplicateResourceException("Phone number already exists: " + phone);
        }
        if (ownerRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Email already exists: " + email);
        }
        owner.setFullName(request.getFullName().trim());
        owner.setPhone(phone);
        owner.setEmail(email);
        return toDTO(ownerRepository.save(owner));
    }

    @Transactional
    public OwnerSummaryDTO patch(Long id, UpdateOwnerRequest request) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));
        if (request.getFullName() != null) {
            if (request.getFullName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName cannot be blank");
            }
            owner.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            if (request.getPhone().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone cannot be blank");
            }
            String phone = request.getPhone().trim();
            if (ownerRepository.existsByPhoneAndIdNot(phone, id)) {
                throw new DuplicateResourceException("Phone number already exists: " + phone);
            }
            owner.setPhone(phone);
        }
        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email cannot be blank");
            }
            String email = request.getEmail().trim();
            if (ownerRepository.existsByEmailAndIdNot(email, id)) {
                throw new DuplicateResourceException("Email already exists: " + email);
            }
            owner.setEmail(email);
        }
        return toDTO(ownerRepository.save(owner));
    }

    @Transactional
    public void delete(Long id) {
        if (!ownerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Owner not found with id: " + id);
        }
        if (petRepository.existsByOwnerId(id)) {
            throw new ConflictException("Cannot delete owner with registered pets. Reassign or remove pets first.");
        }
        ownerRepository.deleteById(id);
    }
}
