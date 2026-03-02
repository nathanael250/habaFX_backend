package org.haba.habafx.config;

import org.haba.habafx.entities.Role;
import org.haba.habafx.entities.User;
import org.haba.habafx.repositories.RoleRepository;
import org.haba.habafx.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    private static final String DEFAULT_SUPER_ADMIN_EMAIL = "superadmin@habafx.com";
    private static final String DEFAULT_SUPER_ADMIN_PASSWORD = "Admin@123";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Starting data initialization...");

        // Initialize super admin user
        initializeSuperAdmin();

        // Set passwords for users without passwords
        setPasswordsForUsersWithoutPassword();

        logger.info("Data initialization completed.");
    }

    private void initializeSuperAdmin() {
        Optional<User> existingUser = userRepository.findByEmail(DEFAULT_SUPER_ADMIN_EMAIL);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            boolean updated = false;

            // Set password if not set
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                String hashedPassword = passwordEncoder.encode(DEFAULT_SUPER_ADMIN_PASSWORD);
                user.setPassword(hashedPassword);
                updated = true;
                logger.info("Set default password for super admin user: {}", DEFAULT_SUPER_ADMIN_EMAIL);
            }

            // Ensure super admin flag is set
            if (!Boolean.TRUE.equals(user.getIsSuperAdmin())) {
                user.setIsSuperAdmin(true);
                updated = true;
                logger.info("Set isSuperAdmin flag for user: {}", DEFAULT_SUPER_ADMIN_EMAIL);
            }

            // Assign Super Admin role if not already assigned
            roleRepository.findByName("Super Admin").ifPresent(role -> {
                if (!user.getRoles().contains(role)) {
                    user.getRoles().add(role);
                    logger.info("Assigned Super Admin role to user: {}", DEFAULT_SUPER_ADMIN_EMAIL);
                }
            });

            if (updated) {
                userRepository.save(user);
            }
        } else {
            // Create super admin user if it doesn't exist
            User superAdmin = new User();
            superAdmin.setName("Super Administrator");
            superAdmin.setEmail(DEFAULT_SUPER_ADMIN_EMAIL);
            superAdmin.setPassword(passwordEncoder.encode(DEFAULT_SUPER_ADMIN_PASSWORD));
            superAdmin.setIsSuperAdmin(true);
            superAdmin.setIsActive(true);

            // Assign Super Admin role
            roleRepository.findByName("Super Admin").ifPresent(role -> {
                superAdmin.getRoles().add(role);
            });

            userRepository.save(superAdmin);
            logger.info("Created super admin user: {} with default password", DEFAULT_SUPER_ADMIN_EMAIL);
        }
    }

    private void setPasswordsForUsersWithoutPassword() {
        userRepository.findAll().forEach(user -> {
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                // Set a default password for users without passwords
                // Default password is the same as super admin for convenience
                // In production, you might want to generate random passwords or require password reset
                String hashedPassword = passwordEncoder.encode(DEFAULT_SUPER_ADMIN_PASSWORD);
                user.setPassword(hashedPassword);
                userRepository.save(user);
                logger.info("Set default password for user: {} ({})", user.getEmail(), user.getName());
            }
        });
    }
}
