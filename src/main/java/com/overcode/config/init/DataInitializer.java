package com.overcode.config.init;

import com.overcode.entity.AppUser;
import com.overcode.entity.Role;
import com.overcode.repository.AppUserRepository;
import com.overcode.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RoleRepository roleRepository,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Initialize roles
        Role userRole = findOrCreateRole("ROLE_USER");
        Role adminRole = findOrCreateRole("ROLE_ADMIN");

        // 2. Initialize accounts
        createUserIfNotExists(
                "user",
                "user@example.com",
                "User@12345",
                userRole
        );

        createUserIfNotExists(
                "admin",
                "admin@example.com",
                "Admin@12345",
                userRole,
                adminRole
        );
    }

    private Role findOrCreateRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() ->
                        roleRepository.save(new Role(roleName))
                );
    }

    private void createUserIfNotExists(
            String username,
            String email,
            String rawPassword,
            Role... roles
    ) {
        if (appUserRepository.existsByUsername(username)) {
            return;
        }

        AppUser user = new AppUser(
                username,
                email,
                passwordEncoder.encode(rawPassword)
        );

        for (Role role : roles) {
            user.addRole(role);
        }

        appUserRepository.save(user);
    }
}
