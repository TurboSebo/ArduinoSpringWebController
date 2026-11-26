package io.github.turbosebo.arduinospringwebcontroller.auth;

import java.util.List;

/**
 * Kontrakt przyszłej obsługi logowania i kont.
 *
 * Implementacja powinna weryfikować uprawnienia administratora przy
 * zarządzaniu kontami oraz wymuszać zmianę hasła tymczasowego przed dostępem
 * do panelu. Ten interfejs nie zapewnia jeszcze uwierzytelniania ani dostępu do bazy.</p>
 */
public interface AuthenticationService {

    Account authenticate(String username, String password);

    Account createUser(String username, String initialPassword);

    void blockUser(long accountId);

    void deleteUser(long accountId);

    String resetPassword(long accountId);

    Account changeTemporaryPassword(long accountId, String temporaryPassword, String newPassword);

    enum Role {
        ADMINISTRATOR,
        USER
    }

    void unblockUser(long accountId);

    List<Account> listUsers();

    record Account(long id, String username, Role role, boolean blocked, boolean mustChangePassword) {
    }
}
