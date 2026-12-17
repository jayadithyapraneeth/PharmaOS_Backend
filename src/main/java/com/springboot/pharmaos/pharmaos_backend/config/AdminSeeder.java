package com.springboot.pharmaos.pharmaos_backend.config;

import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

//@Component//without this annotation seeder don't get executed in the server startup
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        UserDetails admin = userRepository.findByEmailid("admin@pharmaos.com").orElseGet(UserDetails::new);

        admin.setUserid("ADM_2026_001");
        admin.setFullname("System Administrator");
        admin.setEmailid("admin@pharmaos.com");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!")); // Encodes natively at startup
        admin.setPhoneno("9999999999");
        admin.setRole(UserRole.ADMINISTRATOR);
        admin.setAccountstatus("ACTIVE");
        admin.setDocumentverificationstatus("APPROVED");

        userRepository.saveAndFlush(admin);
    }
}