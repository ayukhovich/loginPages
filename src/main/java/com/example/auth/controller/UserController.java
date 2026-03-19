package com.example.auth.controller;

import com.example.auth.dto.UpdateNameRequest;
import com.example.auth.dto.UserDto;
import com.example.auth.entity.User;
import com.example.auth.exception.UserNotFoundException;
import com.example.auth.repository.UserRepository;
import com.example.auth.service.ActivityLogService;
import com.example.auth.service.DeactivationService;
import com.example.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final DeactivationService deactivationService;

    @Autowired
    public UserController(UserService userService, UserRepository userRepository, 
                        ActivityLogService activityLogService,
                        DeactivationService deactivationService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
        this.deactivationService = deactivationService;
    }

    @GetMapping("/current")
    @Operation(summary = "Get current user", description = "Returns information about the authenticated user")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {
        String userId = authentication.getName();
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return ResponseEntity.ok(UserDto.from(user));
    }

    @PutMapping("/name")
    @Operation(summary = "Update username", description = "Update the username of the authenticated user")
    public ResponseEntity<UserDto> updateName(
            Authentication authentication,
            @Valid @RequestBody UpdateNameRequest request) {
        String userId = authentication.getName();
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        User updatedUser = userService.updateUsername(user.getId(), request.getUsername());
        return ResponseEntity.ok(UserDto.from(updatedUser));
    }

    @PostMapping("/ping")
    @Operation(summary = "Session ping", description = "Keep the session alive, called periodically by the client")
    public ResponseEntity<Map<String, Object>> ping(Authentication authentication, HttpServletRequest request) {
        String userId = authentication.getName();
        activityLogService.logSessionPing(userId, request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        
        if (deactivationService.isUserDeactivated(userId)) {
            response.put("deactivated", true);
            response.put("message", deactivationService.getDeactivationMessage(userId));
        }
        
        return ResponseEntity.ok(response);
    }
}
