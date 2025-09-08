package com.school.management.school_management_system.controller;

import com.school.management.school_management_system.Enum.RoleType;
import com.school.management.school_management_system.dto.AuthRequest;
import com.school.management.school_management_system.dto.AuthResponse;
import com.school.management.school_management_system.dto.RegisterRequest;
import com.school.management.school_management_system.Enum.RoleType;
import com.school.management.school_management_system.entity.Student;
import com.school.management.school_management_system.entity.Teacher;
import com.school.management.school_management_system.entity.User;
import com.school.management.school_management_system.repository.UserRepository;
import com.school.management.school_management_system.service.RoleService;
import com.school.management.school_management_system.repository.RoleRepository;
import com.school.management.school_management_system.security.CustomUserDetailsService;
import com.school.management.school_management_system.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // ================= Register =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        Set<String> roleNames = req.getRoles();
        var roles = roleService.getRolesFromNames(roleNames);

        User u;
        if (roleNames != null && roleNames.contains("ROLE_STUDENT")) {
            Student s = new Student();
            s.setFirstName(req.getFirstName());
            s.setLastName(req.getLastName());
            s.setAge(req.getAge());
            s.setDepartment(req.getDepartment());
            u = s;
        } else if (roleNames != null && roleNames.contains("ROLE_TEACHER")) {
            Teacher t = new Teacher();
            t.setFirstName(req.getFirstName());
            t.setLastName(req.getLastName());
            t.setSubject(req.getSubject());
            u = t;
        } else {
            u = new User();
        }

        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setRoles(roles);

        userRepository.save(u);
        return ResponseEntity.ok("User registered successfully");
    }

    // ================= Login =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        var userOpt = userRepository.findByUsername(req.getUsername());
        if (userOpt.isEmpty())
            return ResponseEntity.status(401).body("Invalid username or password");

        var user = userOpt.get();

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            return ResponseEntity.status(401).body("Invalid username or password");

        // Load UserDetails to include roles in JWT
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtils.generateToken(userDetails);

        // Determine user role for response
        String role;
        if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_STUDENT)) {
            role = "STUDENT";
        } else if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_TEACHER)) {
            role = "TEACHER";
        } else if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN)) {
            role = "ADMIN";
        } else {
            role = "USER";
        }

        return ResponseEntity.ok(new AuthResponse(token));
    }
}
