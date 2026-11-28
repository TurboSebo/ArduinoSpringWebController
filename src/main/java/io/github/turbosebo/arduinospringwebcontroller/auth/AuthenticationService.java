package io.github.turbosebo.arduinospringwebcontroller.auth;

import java.util.List;


public interface AuthenticationService {

    Account authenticate(String username, String password);

    Account createUser(String username, String initialPassword);

    void blockUser(long accountId);

    void deleteUser(long accountId);

    String resetPassword(long accountId);

    Account changePassword(long accountId, String currentPassword, String newPassword);

    enum Role {
        ADMINISTRATOR,
        USER
    }

    void unblockUser(long accountId);

    List<Account> listUsers();

    record Account(long id, String username, Role role, boolean blocked, boolean mustChangePassword) {
    }
}
