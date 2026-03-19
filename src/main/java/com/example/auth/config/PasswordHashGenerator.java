package com.example.auth.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordHashGenerator {

    @Bean
    CommandLineRunner generateHash(PasswordEncoder encoder) {
        return args -> {
            System.out.println("========================================");
            System.out.println("Password 'admin' BCrypt hash:");
            System.out.println(encoder.encode("admin"));
            System.out.println("========================================");
        };
    }
}
