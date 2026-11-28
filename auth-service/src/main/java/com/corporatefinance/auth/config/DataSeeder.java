package com.corporatefinance.auth.config;

import com.corporatefinance.auth.model.AppUser;
import com.corporatefinance.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates demo accounts on first start: admin/admin123 (ADMIN) and user/user123 (USER). */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByUsername("admin")) {
                repo.save(new AppUser("admin", encoder.encode("admin123"), "ADMIN"));
            }
            if (!repo.existsByUsername("user")) {
                repo.save(new AppUser("user", encoder.encode("user123"), "USER"));
            }
        };
    }
}
