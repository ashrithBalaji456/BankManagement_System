package com.bankms.config;

import com.bankms.domain.Role;
import com.bankms.domain.User;
import com.bankms.repository.RoleRepository;
import com.bankms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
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
                admin.setPassword(encoder.encode("adminpass"));
                Role adminRole = roleRepository.findById("ADMIN").orElseThrow();
                admin.getRoles().add(adminRole);
                userRepository.save(admin);
            }
        };
    }
}
