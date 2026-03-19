package com.example.auth.service;

import com.example.auth.dto.CreateRoleRequest;
import com.example.auth.dto.RoleDto;
import com.example.auth.entity.Role;
import com.example.auth.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    @Autowired
    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional
    public RoleDto createRole(CreateRoleRequest request) {
        if (roleRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Role already exists: " + request.getName());
        }

        if (request.isDefaultRole()) {
            roleRepository.findByDefaultRoleTrue().ifPresent(existing -> {
                existing.setDefaultRole(false);
                roleRepository.save(existing);
            });
        }

        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setDefaultRole(request.isDefaultRole());

        Role saved = roleRepository.save(role);
        return RoleDto.from(saved);
    }

    public List<RoleDto> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(RoleDto::from)
                .collect(Collectors.toList());
    }

    public Role getRoleByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + name));
    }

    public Role getDefaultRole() {
        return roleRepository.findByDefaultRoleTrue()
                .orElseThrow(() -> new IllegalStateException("No default role configured"));
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        
        if (role.isDefaultRole()) {
            throw new IllegalArgumentException("Cannot delete default role");
        }

        roleRepository.delete(role);
    }

    @Transactional
    public RoleDto setDefaultRole(String roleName) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
        
        // Remove default from other roles
        roleRepository.findByDefaultRoleTrue().ifPresent(existing -> {
            if (!existing.getId().equals(role.getId())) {
                existing.setDefaultRole(false);
                roleRepository.save(existing);
            }
        });
        
        // Set this role as default
        role.setDefaultRole(true);
        Role saved = roleRepository.save(role);
        return RoleDto.from(saved);
    }
}
