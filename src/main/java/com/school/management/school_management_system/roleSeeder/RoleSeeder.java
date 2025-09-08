package com.school.management.school_management_system.roleSeeder;

import com.school.management.school_management_system.Enum.RoleType;
import com.school.management.school_management_system.entity.Role;
import com.school.management.school_management_system.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        for (RoleType roleType : RoleType.values()) {
            createRoleIfNotExists(roleType);
        }
    }

    private void createRoleIfNotExists(RoleType roleType) {
        if (roleRepository.findByName(roleType).isEmpty()) {
            roleRepository.save(new Role(null, roleType));
        }
    }
}

