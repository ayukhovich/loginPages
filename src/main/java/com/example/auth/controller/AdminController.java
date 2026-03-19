package com.example.auth.controller;

import com.example.auth.dto.*;
import com.example.auth.entity.User;
import com.example.auth.service.ActivityLogService;
import com.example.auth.service.DeactivationService;
import com.example.auth.service.RoleService;
import com.example.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserService userService;
    private final DeactivationService deactivationService;
    private final ActivityLogService activityLogService;
    private final RoleService roleService;

    @Autowired
    public AdminController(UserService userService, 
                         DeactivationService deactivationService,
                         ActivityLogService activityLogService,
                         RoleService roleService) {
        this.userService = userService;
        this.deactivationService = deactivationService;
        this.activityLogService = activityLogService;
        this.roleService = roleService;
    }

    @GetMapping("/users")
    @Operation(summary = "Get all users", description = "Returns a list of all registered users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers().stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Update user role", description = "Change the role of a user")
    public ResponseEntity<UserDto> updateUserRole(
            @PathVariable Long id,
            @RequestBody UpdateRoleRequest request) {
        User updatedUser = userService.updateUserRole(id, request.getRoleName());
        return ResponseEntity.ok(UserDto.from(updatedUser));
    }

    @PutMapping("/users/{id}/verify")
    @Operation(summary = "Verify user", description = "Manually verify a user account")
    public ResponseEntity<UserDto> verifyUser(@PathVariable Long id, Authentication authentication) {
        User verifiedUser = userService.verifyUserManual(id, authentication.getName());
        return ResponseEntity.ok(UserDto.from(verifiedUser));
    }

    @PostMapping("/users/deactivate")
    @Operation(summary = "Deactivate user", description = "Temporarily deactivate a user account")
    public ResponseEntity<UserDeactivationDto> deactivateUser(
            @RequestBody DeactivationRequest request,
            Authentication authentication) {
        UserDeactivationDto deactivation = deactivationService.deactivateUser(
            request, authentication.getName());
        return ResponseEntity.ok(deactivation);
    }

    @PostMapping("/users/{userId}/reactivate")
    @Operation(summary = "Reactivate user", description = "Reactivate a deactivated user account")
    public ResponseEntity<Void> reactivateUser(@PathVariable String userId) {
        deactivationService.reactivateUser(userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{userId}/deactivations")
    @Operation(summary = "Fully reactivate user", description = "Delete all deactivation records for a user")
    public ResponseEntity<Void> fullyReactivateUser(@PathVariable String userId) {
        deactivationService.reactivateUserFully(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users/{userId}/deactivation")
    @Operation(summary = "Get user deactivation status", description = "Get the deactivation status of a user")
    public ResponseEntity<UserDeactivationDto> getUserDeactivationStatus(@PathVariable String userId) {
        return deactivationService.getUserDeactivationStatus(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/deactivations")
    @Operation(summary = "Get all deactivations", description = "Returns all user deactivations")
    public ResponseEntity<List<UserDeactivationDto>> getAllDeactivations() {
        return ResponseEntity.ok(deactivationService.getAllDeactivations());
    }

    @GetMapping("/activity-logs")
    @Operation(summary = "Get all activity logs", description = "Returns recent login/logout activity logs")
    public ResponseEntity<List<ActivityLogDto>> getAllActivityLogs() {
        return ResponseEntity.ok(activityLogService.getRecentActivityLogs());
    }

    @GetMapping("/users/{userId}/activity-logs")
    @Operation(summary = "Get user activity logs", description = "Returns activity logs for a specific user")
    public ResponseEntity<List<ActivityLogDto>> getUserActivityLogs(@PathVariable String userId) {
        return ResponseEntity.ok(activityLogService.getUserActivityLogs(userId));
    }

    @GetMapping("/roles")
    @Operation(summary = "Get all roles", description = "Returns a list of all roles")
    public ResponseEntity<List<RoleDto>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PostMapping("/roles")
    @Operation(summary = "Create role", description = "Create a new role")
    public ResponseEntity<RoleDto> createRole(@RequestBody CreateRoleRequest request) {
        RoleDto role = roleService.createRole(request);
        return ResponseEntity.ok(role);
    }

    @DeleteMapping("/roles/{id}")
    @Operation(summary = "Delete role", description = "Delete a role")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/roles/set-default/{roleName}")
    @Operation(summary = "Set default role", description = "Set a role as the default for new users")
    public ResponseEntity<RoleDto> setDefaultRole(@PathVariable String roleName) {
        RoleDto role = roleService.setDefaultRole(roleName);
        return ResponseEntity.ok(role);
    }

    @PostMapping("/users/create")
    @Operation(summary = "Create user", description = "Create a new user (admin only)")
    public ResponseEntity<UserDto> createUser(@RequestBody CreateUserRequest request) {
        User user = userService.createUserByAdmin(request);
        return ResponseEntity.ok(UserDto.from(user));
    }

    @DeleteMapping("/deactivations/{id}")
    @Operation(summary = "Delete deactivation", description = "Delete a deactivation record")
    public ResponseEntity<Void> deleteDeactivation(@PathVariable Long id) {
        deactivationService.deleteDeactivation(id);
        return ResponseEntity.ok().build();
    }
}
