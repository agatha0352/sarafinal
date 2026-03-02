package com.sara;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sara.entity.User;
import com.sara.repository.UserRepository;

@SpringBootApplication
public class SaraApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaraApplication.class, args);
    }

    @Bean
    CommandLineRunner ensureAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            User admin = userRepository.findByUsername("admin").orElseGet(User::new);
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setEmail("admin@sara.com");
            admin.setFullName("System Administrator");
            admin.setPhoneNumber("+1234567890");
            admin.setAddress("123 Admin Street");
            admin.setCity("Washington");
            admin.setState("DC");
            admin.setZipCode("20001");
            admin.setRole(User.UserRole.ADMIN);
            admin.setEnabled(true);
            admin.setVerified(true);
            userRepository.save(admin);
        };
    }
}