package com.enset.codevault.config;

import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Provider;
import com.enset.codevault.user.enums.Role;
import com.enset.codevault.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * @author ELHAID Yousef
 **/
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("admin@codevault.com")) {
            return;
        }

        User admin = User.builder()
                .email("admin@codevault.com")
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .provider(Provider.LOCAL)
                .role(Role.ADMIN)
                .active(true)
                .displayName("System Admin")
                .build();

        userRepository.save(admin);
        log.info("Admin user seeded — email: admin@codevault.com / password: admin123");
    }
}