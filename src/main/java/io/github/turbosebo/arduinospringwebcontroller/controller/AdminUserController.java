package io.github.turbosebo.arduinospringwebcontroller.controller;

import io.github.turbosebo.arduinospringwebcontroller.auth.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AuthenticationService authenticationService;

    public AdminUserController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    public record CreateUserRequest(String username, String initialPassword) {}

    @GetMapping
    public List<AuthenticationService.Account> listUsers() {
        return authenticationService.listUsers();
    }

    @PostMapping
    public ResponseEntity<AuthenticationService.Account> createUser(@RequestBody CreateUserRequest body) {
        AuthenticationService.Account created = authenticationService.createUser(body.username(), body.initialPassword());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<?> blockUser(@PathVariable long id) {
        authenticationService.blockUser(id);
        return ResponseEntity.ok(Map.of("message", "Konto zostało zablokowane."));
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<?> unblockUser(@PathVariable long id) {
        authenticationService.unblockUser(id);
        return ResponseEntity.ok(Map.of("message", "Konto zostało odblokowane."));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable long id) {
        String temporaryPassword = authenticationService.resetPassword(id);
        return ResponseEntity.ok(Map.of(
                "message", "Wygenerowano hasło tymczasowe.",
                "temporaryPassword", temporaryPassword
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable long id) {
        authenticationService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "Konto zostało usunięte."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<?> handleConflict(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
    }
}