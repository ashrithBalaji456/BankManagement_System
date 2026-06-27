package com.bankms.config;

import com.bankms.domain.Role;
import com.bankms.domain.User;
import com.bankms.repository.RoleRepository;
import com.bankms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local")
public class DataInitializer {
    @Bean
    CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            if (roleRepository.count() == 0) {
                roleRepository.save(new Role("ADMIN"));
                roleRepository.save(new Role("MANAGER"));
                roleRepository.save(new Role("CUSTOMER"));
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setPassword(encoder.encode("Admin@123"));
                admin.setFullName("System Administrator");
                admin.setMobileNumber("9999999999");
                admin.setAadhaarNumber("999999999999");
                admin.setPanNumber("ADMIN1234A");
                admin.setAddress("Head Office");
                admin.setCity("Mumbai");
                admin.setState("Maharashtra");
                admin.setPinCode("400001");
                admin.setCountry("India");
                admin.setSecurityQuestion("Default admin question");
                admin.setSecurityAnswerHash(encoder.encode("admin"));
                Role adminRole = roleRepository.findById("ADMIN").orElseThrow();
                admin.getRoles().add(adminRole);
                userRepository.save(admin);
            }
        };
    }
}
