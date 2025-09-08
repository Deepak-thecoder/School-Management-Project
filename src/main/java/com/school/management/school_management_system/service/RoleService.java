package com.school.management.school_management_system.service;


import com.school.management.school_management_system.Enum.RoleType;
import com.school.management.school_management_system.entity.Role;
import com.school.management.school_management_system.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Set<Role> getRolesFromNames(Set<String> roleNames) {
        Set<Role> roles = new HashSet<>();

        for (String name : roleNames) {
            try {
                RoleType roleType = RoleType.valueOf(name); // Convert string to enum
                roleRepository.findByName(roleType).ifPresent(roles::add);
            } catch (IllegalArgumentException e) {
                // Optionally log or handle unknown role names
                System.out.println("Unknown role: " + name);
            }
        }

        return roles;
    }
}


