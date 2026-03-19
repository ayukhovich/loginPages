package com.example.auth.service;

import com.example.auth.dto.CreateUserRequest;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.exception.InvalidTokenException;
import com.example.auth.exception.UserAlreadyExistsException;
import com.example.auth.exception.UserNotFoundException;
import com.example.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final RoleService roleService;

    @Value("${app.password.min-length:1}")
    private int passwordMinLength;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      EmailService emailService, RoleService roleService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.roleService = roleService;
    }

    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new UserAlreadyExistsException("User ID already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists");
        }
        
        if (request.getPassword().length() < passwordMinLength) {
            throw new IllegalArgumentException("Password must be at least " + passwordMinLength + " characters");
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = new User();
        user.setUserId(request.getUserId());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setVerified(false);
        
        Role defaultRole = roleService.getDefaultRole();
        user.setRole(defaultRole);
        
        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setTokenExpiryDate(LocalDateTime.now().plusHours(24));

        User savedUser = userRepository.save(user);
        savedUser.setVerificationEmailSentAt(LocalDateTime.now());
        savedUser = userRepository.save(savedUser);
        emailService.sendVerificationEmail(savedUser);
        
        return savedUser;
    }

    @Transactional
    public User verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid verification token"));

        if (user.getTokenExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Verification token has expired");
        }

        user.setVerified(true);
        user.setVerifiedAt(LocalDateTime.now());
        user.setManuallyVerified(false);
        user.setVerificationToken(null);
        user.setTokenExpiryDate(null);
        
        return userRepository.save(user);
    }

    public User findByUserId(String userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateUsername(Long userId, String newUsername) {
        User user = findById(userId);
        user.setUsername(newUsername);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUserRole(Long userId, String roleName) {
        User user = findById(userId);
        Role role = roleService.getRoleByName(roleName);
        user.setRole(role);
        return userRepository.save(user);
    }

    @Transactional
    public User verifyUserManual(Long userId, String verifiedBy) {
        User user = findById(userId);
        user.setVerified(true);
        user.setVerifiedAt(LocalDateTime.now());
        user.setManuallyVerified(true);
        user.setVerifiedBy(verifiedBy);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public User createUserByAdmin(CreateUserRequest request) {
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new UserAlreadyExistsException("User ID already exists");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists");
        }
        
        if (request.getPassword().length() < passwordMinLength) {
            throw new IllegalArgumentException("Password must be at least " + passwordMinLength + " characters");
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = new User();
        user.setUserId(request.getUserId());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setVerified(true);
        
        Role role = roleService.getRoleByName(request.getRoleName());
        user.setRole(role);

        User savedUser = userRepository.save(user);
        
        if (request.isSendEmail()) {
            emailService.sendAdminCreatedUserEmail(savedUser, request.getPassword());
        }
        
        return savedUser;
    }
}
