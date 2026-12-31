package com.databreach360.config;

import com.databreach360.domain.entity.Role;
import com.databreach360.domain.entity.User;
import com.databreach360.repository.RoleRepository;
import com.databreach360.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class BootstrapAdminConfig {
    @Bean
    CommandLineRunner bootstrapAdministrator(UserRepository users, RoleRepository roles,
            PasswordEncoder encoder,
            @Value("${app.bootstrap-admin.enabled:false}") boolean enabled,
            @Value("${app.bootstrap-admin.full-name:}") String fullName,
            @Value("${app.bootstrap-admin.email:}") String email,
            @Value("${app.bootstrap-admin.password:}") String password) {
        return args -> {
            if (!enabled) return;
            if (fullName.isBlank() || email.isBlank() || password.length() < 14) {
                throw new IllegalStateException("Bootstrap administrator requires a name, email, and password of at least 14 characters.");
            }
            if (users.existsByEmailIgnoreCase(email)) return;
            Role adminRole = roles.findByCode("SYSTEM_ADMINISTRATOR")
                .orElseThrow(() -> new IllegalStateException("SYSTEM_ADMINISTRATOR role is missing. Check Flyway migrations."));
            User admin = new User(fullName.trim(), email.trim().toLowerCase(), encoder.encode(password));
            admin.addRole(adminRole);
            users.save(admin);
        };
    }
}
