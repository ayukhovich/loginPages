package com.example.auth.controller;

import com.example.auth.dto.ApiKeyResponse;
import com.example.auth.dto.GenerateKeyRequest;
import com.example.auth.service.ApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping
@Tag(name = "Authentication", description = "API Key generation")
public class AuthApiController {

    private final ApiKeyService apiKeyService;

    @Autowired
    public AuthApiController(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @PostMapping("/generateKey")
    @Operation(summary = "Generate API Key", description = "Generate a new API key for accessing protected endpoints")
    public ResponseEntity<?> generateKey(@Valid @RequestBody GenerateKeyRequest request) {
        try {
            ApiKeyResponse response = apiKeyService.generateApiKey(request.getUserId(), request.getPassword());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "AUTHENTICATION_FAILED",
                "message", e.getMessage()
            ));
        }
    }
}
