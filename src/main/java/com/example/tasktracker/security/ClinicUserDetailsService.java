package com.example.tasktracker.security;

import com.example.tasktracker.model.ClinicUser;
import com.example.tasktracker.repository.ClinicUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ClinicUserDetailsService implements UserDetailsService {

    private final ClinicUserRepository clinicUserRepository;

    public ClinicUserDetailsService(ClinicUserRepository clinicUserRepository) {
        this.clinicUserRepository = clinicUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        ClinicUser clinicUser = clinicUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return User.withUsername(clinicUser.getUsername())
                .password(clinicUser.getPasswordHash())
                .roles(clinicUser.getRole())
                .disabled(!Boolean.TRUE.equals(clinicUser.getEnabled()))
                .build();
    }
}
