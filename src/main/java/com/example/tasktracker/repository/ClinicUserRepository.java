package com.example.tasktracker.repository;

import com.example.tasktracker.model.ClinicUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicUserRepository extends JpaRepository<ClinicUser, Long> {
    Optional<ClinicUser> findByUsername(String username);
}
