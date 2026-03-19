package com.example.auth.repository;

import com.example.auth.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {
    
    Optional<ApiKey> findByApiKeyAndActiveTrue(String apiKey);
    
    void deleteByUser_userId(String userId);
}
