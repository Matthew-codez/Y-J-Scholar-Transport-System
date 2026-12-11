package com.ywshuttle.transport.security;

import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.domain.enums.Role;
import com.ywshuttle.transport.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first ADMIN account on startup, from environment variables, if no admin exists.
 * Without this there is no way to obtain an admin, because registration only creates USER accounts.
 */
@Component
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.username:}")
    private String username;

    @Value("${app.bootstrap.admin.email:}")
    private String email;

    @Value("${app.bootstrap.admin.password:}")
    private String password;

    public AdminBootstrap(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            return;
        }
        if (repository.countByRole(Role.ADMIN.name()) > 0) {
            return;
        }
        if (password.length() < 8) {
            log.warn("ADMIN_PASSWORD is shorter than 8 characters; skipping admin bootstrap");
            return;
        }
        if (repository.findByUsername(username).isPresent() || repository.findByEmail(email).isPresent()) {
            log.warn("Admin bootstrap skipped: username or email already in use by a non-admin account");
            return;
        }
        repository.save(new UserAccount(username, email, passwordEncoder.encode(password), Role.ADMIN.name()));
        log.info("Bootstrap admin account '{}' created", username);
    }
}
