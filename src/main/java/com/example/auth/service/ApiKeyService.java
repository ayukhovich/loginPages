package com.example.auth.service;

import com.example.auth.dto.ApiKeyResponse;
import com.example.auth.entity.ApiKey;
import com.example.auth.entity.User;
import com.example.auth.repository.ApiKeyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

@Service
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.apikey.lifetime-hours:24}")
    private long lifetimeHours;

    private static final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public ApiKeyService(ApiKeyRepository apiKeyRepository, UserService userService, PasswordEncoder passwordEncoder) {
        this.apiKeyRepository = apiKeyRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ApiKeyResponse generateApiKey(String userId, String password) {
        User user = userService.findByUserId(userId);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (!user.isVerified()) {
            throw new IllegalArgumentException("User is not verified");
        }

        apiKeyRepository.deleteByUserId(userId);

        String rawKey = generateSecureKey();
        String encodedKey = Base64.getUrlEncoder().withoutPadding().encodeToString(rawKey.getBytes());

        ApiKey apiKey = new ApiKey();
        apiKey.setApiKey(encodedKey);
        apiKey.setUserId(userId);
        apiKey.setExpiryDate(LocalDateTime.now().plusHours(lifetimeHours));
        apiKey.setActive(true);

        apiKeyRepository.save(apiKey);

        return new ApiKeyResponse(
            encodedKey,
            userId,
            apiKey.getExpiryDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
            lifetimeHours
        );
    }

    public Optional<ApiKey> validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            return Optional.empty();
        }

        String cleanKey = apiKey.startsWith("Bearer ") ? apiKey.substring(7) : apiKey;

        return apiKeyRepository.findByApiKeyAndActiveTrue(cleanKey)
            .filter(key -> !key.isExpired());
    }

    @Transactional
    public void revokeApiKey(String apiKey) {
        String cleanKey = apiKey.startsWith("Bearer ") ? apiKey.substring(7) : apiKey;
        apiKeyRepository.findByApiKeyAndActiveTrue(cleanKey)
            .ifPresent(key -> {
                key.setActive(false);
                apiKeyRepository.save(key);
            });
    }

    private String generateSecureKey() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
