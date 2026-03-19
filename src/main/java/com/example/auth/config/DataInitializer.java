package com.example.auth.config;

import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.repository.RoleRepository;
import com.example.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.admin.user-id:admin}")
    private String adminUserId;

    @Value("${app.admin.username:Admin}")
    private String adminUsername;

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
                Role role = new Role();
                role.setName("ADMIN");
                role.setDescription("Administrator role with full access");
                role.setDefaultRole(false);
                return roleRepository.save(role);
            });

            Role userRole = roleRepository.findByName("USER").orElseGet(() -> {
                Role role = new Role();
                role.setName("USER");
                role.setDescription("Default user role");
                role.setDefaultRole(true);
                return roleRepository.save(role);
            });

            if (userRepository.findByUserId(adminUserId).isEmpty()) {
                User admin = new User();
                admin.setUserId(adminUserId);
                admin.setPassword("$2a$10$33cENBt5okma..y5ZjCjw.UIX1PPOUGLuQONQVp1OMYa2fKOlI1JK");
                admin.setUsername(adminUsername);
                admin.setEmail("admin@example.com");
                admin.setRole(adminRole);
                admin.setVerified(true);
                userRepository.save(admin);
            }
        };
    }
}
