package com.seatforge.backend.identity.service;

import com.seatforge.backend.identity.dto.RegisterRequest;
import com.seatforge.backend.identity.entity.Role;
import com.seatforge.backend.identity.entity.User;
import com.seatforge.backend.identity.entity.UserRole;
import com.seatforge.backend.identity.repository.RoleRepository;
import com.seatforge.backend.identity.repository.UserRepository;
import com.seatforge.backend.identity.repository.UserRoleRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {

        String normalizedEmail =
                request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException("Customer role not found"));

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setStatus("ACTIVE");

        User savedUser = userRepository.save(user);

        UserRole userRole = new UserRole(savedUser, customerRole);

        userRoleRepository.save(userRole);

        return savedUser;
    }
}
