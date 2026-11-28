package com.rubdev476.next_ride.auth.admin;

import com.rubdev476.next_ride.auth.user.Role;
import com.rubdev476.next_ride.auth.user.User;
import com.rubdev476.next_ride.auth.user.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "app.admin.bootstrap-enabled", havingValue = "true", matchIfMissing = true)
public class AdminUserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean bootstrapEnabled;
    private final String defaultUsername;
    private final String defaultEmail;
    private final String defaultPassword;

    public AdminUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.bootstrap-enabled:true}") boolean bootstrapEnabled,
            @Value("${app.admin.username}") String defaultUsername,
            @Value("${app.admin.email}") String defaultEmail,
            @Value("${app.admin.password}") String defaultPassword
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bootstrapEnabled = bootstrapEnabled;
        this.defaultUsername = defaultUsername;
        this.defaultEmail = defaultEmail;
        this.defaultPassword = defaultPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!bootstrapEnabled || userRepository.existsByUsername(defaultUsername)) {
            return;
        }

        User admin = new User();
        admin.setUsername(defaultUsername);
        admin.setEmail(defaultEmail);
        admin.setPassword(passwordEncoder.encode(defaultPassword));
        admin.setRole(Role.ROLE_SUPER_ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);
        log.info("Default super admin user '{}' created with BCrypt password", defaultUsername);
    }
}
