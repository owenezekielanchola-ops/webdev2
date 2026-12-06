package com.example.tasktracker.service;

import com.example.tasktracker.dto.CreatePetRequest;
import com.example.tasktracker.dto.PetDTO;
import com.example.tasktracker.dto.UpdatePetRequest;
import com.example.tasktracker.exception.ConflictException;
import com.example.tasktracker.exception.DuplicateResourceException;
import com.example.tasktracker.exception.ResourceNotFoundException;
import com.example.tasktracker.model.Owner;
import com.example.tasktracker.model.Pet;
import com.example.tasktracker.repository.AppointmentRepository;
import com.example.tasktracker.repository.OwnerRepository;
import com.example.tasktracker.repository.PetRepository;
import com.example.tasktracker.repository.VaccinationRecordRepository;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PetService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "microchipNumber", "name", "species", "breed"
    );

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final AppointmentRepository appointmentRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;

    public PetService(
            PetRepository petRepository,
            OwnerRepository ownerRepository,
            AppointmentRepository appointmentRepository,
            VaccinationRecordRepository vaccinationRecordRepository) {
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
        this.appointmentRepository = appointmentRepository;
        this.vaccinationRecordRepository = vaccinationRecordRepository;
    }

    public PetDTO toDTO(Pet pet) {
        Long ownerId = pet.getOwner() != null ? pet.getOwner().getId() : null;
        return new PetDTO(
                pet.getId(),
                pet.getMicrochipNumber(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                ownerId
        );
    }

    @Transactional(readOnly = true)
    public Page<PetDTO> findAll(int page, int size, String sort, String direction, String species) {
        int cappedSize = Math.min(Math.max(size, 1), 100);
        String sortField = sort;
        String sortDirection = direction;
        if (sort != null && sort.contains(",")) {
            String[] parts = sort.split(",");
            sortField = parts[0];
            if (parts.length > 1 && !parts[1].isBlank()) {
                sortDirection = parts[1];
            }
        }
        if (sortField == null || !ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field: " + sortField);
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), cappedSize, Sort.by(dir, sortField));
        Page<Pet> result = (species != null && !species.isBlank())
                ? petRepository.findBySpeciesIgnoreCase(species.trim(), pageable)
                : petRepository.findAll(pageable);
        return result.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public PetDTO findById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + id));
        return toDTO(pet);
    }

    @Transactional
    public PetDTO create(CreatePetRequest request) {
        String microchip = request.getMicrochipNumber().trim();
        if (petRepository.existsByMicrochipNumber(microchip)) {
            throw new DuplicateResourceException("Microchip number already exists: " + microchip);
        }
        Owner owner = ownerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));
        Pet pet = new Pet();
        pet.setMicrochipNumber(microchip);
        pet.setName(request.getName().trim());
        pet.setSpecies(request.getSpecies().trim());
        pet.setBreed(request.getBreed() != null ? request.getBreed().trim() : null);
        pet.setOwner(owner);
        return toDTO(petRepository.save(pet));
    }

    @Transactional
    public PetDTO update(Long id, UpdatePetRequest request) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + id));
        if (request.getMicrochipNumber() == null || request.getMicrochipNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "microchipNumber is required");
        }
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (request.getSpecies() == null || request.getSpecies().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "species is required");
        }
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        String microchip = request.getMicrochipNumber().trim();
        if (petRepository.existsByMicrochipNumberAndIdNot(microchip, id)) {
            throw new DuplicateResourceException("Microchip number already exists: " + microchip);
        }
        Owner owner = ownerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));
        pet.setMicrochipNumber(microchip);
        pet.setName(request.getName().trim());
        pet.setSpecies(request.getSpecies().trim());
        pet.setBreed(request.getBreed() != null ? request.getBreed().trim() : null);
        pet.setOwner(owner);
        return toDTO(petRepository.save(pet));
    }

    @Transactional
    public PetDTO patch(Long id, UpdatePetRequest request) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet not found with id: " + id));
        if (request.getMicrochipNumber() != null) {
            if (request.getMicrochipNumber().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "microchipNumber cannot be blank");
            }
            String microchip = request.getMicrochipNumber().trim();
            if (petRepository.existsByMicrochipNumberAndIdNot(microchip, id)) {
                throw new DuplicateResourceException("Microchip number already exists: " + microchip);
            }
            pet.setMicrochipNumber(microchip);
        }
        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name cannot be blank");
            }
            pet.setName(request.getName().trim());
        }
        if (request.getSpecies() != null) {
            if (request.getSpecies().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "species cannot be blank");
            }
            pet.setSpecies(request.getSpecies().trim());
        }
        if (request.getBreed() != null) {
            pet.setBreed(request.getBreed().trim());
        }
        if (request.getOwnerId() != null) {
            Owner owner = ownerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + request.getOwnerId()));
            pet.setOwner(owner);
        }
        return toDTO(petRepository.save(pet));
    }

    @Transactional
    public void delete(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pet not found with id: " + id);
        }
        if (appointmentRepository.existsByPetId(id) || vaccinationRecordRepository.existsByPetId(id)) {
            throw new ConflictException("Cannot delete pet with existing appointments or vaccination records.");
        }
        petRepository.deleteById(id);
    }
}
