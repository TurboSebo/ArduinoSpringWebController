package io.github.turbosebo.arduinospringwebcontroller.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${fesg.admin.username:admin}")
    private String adminUsername;

    @Value("${fesg.admin.password:admin1234}")
    private String adminPassword;

    public DataInitializer(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.repository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public void run(String... args) {
        if (!repository.existsByUsernameIgnoreCase(adminUsername)) {
            UserAccount admin = new UserAccount(
                    adminUsername,
                    passwordEncoder.encode(adminPassword),
                    AuthenticationService.Role.ADMINISTRATOR,
                    false
            );
            repository.save(admin);
            System.out.println("Utworzono domyślne konto administratora: " + adminUsername);
        }
    }
}