package com.example.tasktracker.security;

import com.example.tasktracker.model.ClinicUser;
import com.example.tasktracker.repository.ClinicUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ClinicUserProvisioner implements CommandLineRunner {

    private final ClinicUserRepository clinicUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String readerPassword;
    private final String managerPassword;

    public ClinicUserProvisioner(
            ClinicUserRepository clinicUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${APP_READER_PASSWORD:}") String readerPassword,
            @Value("${APP_MANAGER_PASSWORD:}") String managerPassword) {
        this.clinicUserRepository = clinicUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.readerPassword = readerPassword;
        this.managerPassword = managerPassword;
    }

    @Override
    public void run(String... args) {
        provisionIfMissing("staff_reader", readerPassword, "READER");
        provisionIfMissing("clinic_manager", managerPassword, "MANAGER");
    }

    private void provisionIfMissing(String username, String rawPassword, String role) {
        if (rawPassword == null || rawPassword.isBlank()) {
            return;
        }
        if (clinicUserRepository.findByUsername(username).isEmpty()) {
            clinicUserRepository.save(new ClinicUser(
                    username,
                    passwordEncoder.encode(rawPassword),
                    role,
                    true
            ));
        }
    }
}
