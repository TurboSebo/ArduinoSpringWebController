package io.github.turbosebo.arduinospringwebcontroller.auth;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
@Transactional
public class DatabaseAuthenticationService implements AuthenticationService {

    private static final String TEMP_PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int TEMP_PASSWORD_LENGTH = 10;
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public DatabaseAuthenticationService(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Account authenticate(String username, String password) {
        UserAccount user = repository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Nieprawidłowy login lub hasło."));

        if (user.isBlocked()) {
            throw new IllegalStateException("Konto zostało zablokowane przez administratora.");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Nieprawidłowy login lub hasło.");
        }

        return user.toAccount();
    }

    @Override
    public Account createUser(String username, String initialPassword) {
        String normalized = username == null ? "" : username.trim();
        if (normalized.length() < 3) {
            throw new IllegalArgumentException("Login musi mieć co najmniej 3 znaki.");
        }
        if (initialPassword == null || initialPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Hasło początkowe musi mieć co najmniej " + MIN_PASSWORD_LENGTH + " znaków.");
        }
        if (repository.existsByUsernameIgnoreCase(normalized)) {
            throw new IllegalStateException("Użytkownik o takim loginie już istnieje.");
        }

        // Nowy użytkownik od razu dostaje flagę wymuszonej zmiany hasła przy pierwszym logowaniu
        UserAccount user = new UserAccount(
                normalized,
                passwordEncoder.encode(initialPassword),
                Role.USER,
                true
        );
        return repository.save(user).toAccount();
    }

    @Override
    public void blockUser(long accountId) {
        UserAccount user = findByIdOrThrow(accountId);
        ensureNotAdministrator(user);
        user.setBlocked(true);
    }

    @Override
    public void unblockUser(long accountId) {
        UserAccount user = findByIdOrThrow(accountId);
        user.setBlocked(false);
    }

    @Override
    public void deleteUser(long accountId) {
        UserAccount user = findByIdOrThrow(accountId);
        ensureNotAdministrator(user);
        repository.delete(user);
    }

    @Override
    public String resetPassword(long accountId) {
        UserAccount user = findByIdOrThrow(accountId);
        ensureNotAdministrator(user);

        String temporaryPassword = generateTemporaryPassword();
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setMustChangePassword(true);
        return temporaryPassword;
    }

    @Override
    public Account changeTemporaryPassword(long accountId, String temporaryPassword, String newPassword) {
        UserAccount user = findByIdOrThrow(accountId);

        if (user.isBlocked()) {
            throw new IllegalStateException("Konto jest zablokowane.");
        }
        if (!passwordEncoder.matches(temporaryPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Obecne hasło tymczasowe jest nieprawidłowe.");
        }
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Nowe hasło musi mieć co najmniej " + MIN_PASSWORD_LENGTH + " znaków.");
        }
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Nowe hasło musi różnić się od tymczasowego.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        return user.toAccount();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> listUsers() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(UserAccount::toAccount)
                .toList();
    }

    private UserAccount findByIdOrThrow(long accountId) {
        return repository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono konta o ID: " + accountId));
    }

    private void ensureNotAdministrator(UserAccount user) {
        if (user.getRole() == Role.ADMINISTRATOR) {
            throw new IllegalStateException("Nie można wykonać tej operacji na koncie administratora.");
        }
    }

    private String generateTemporaryPassword() {
        StringBuilder sb = new StringBuilder(TEMP_PASSWORD_LENGTH);
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            sb.append(TEMP_PASSWORD_CHARS.charAt(secureRandom.nextInt(TEMP_PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }
}