package io.github.turbosebo.arduinospringwebcontroller.controller;

import io.github.turbosebo.arduinospringwebcontroller.auth.AuthenticationService;
import io.github.turbosebo.arduinospringwebcontroller.auth.UserAccount;
import io.github.turbosebo.arduinospringwebcontroller.auth.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AuthenticationService authenticationService;
    private final UserAccountRepository userRepository;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager,
                          AuthenticationService authenticationService,
                          UserAccountRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
    }

    public record LoginRequest(String username, String password) {}
    public record ChangePasswordRequest(String temporaryPassword, String newPassword) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest body,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        if (body == null || body.username() == null || body.password() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Podaj login i hasło."));
        }

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(body.username().trim(), body.password())
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            UserAccount user = userRepository.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
            return ResponseEntity.ok(user.toAccount());
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Konto zostało zablokowane przez administratora."));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Nieprawidłowy login lub hasło."));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Wylogowano."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Brak aktywnej sesji."));
        }
        return userRepository.findByUsernameIgnoreCase(authentication.getName())
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(user.toAccount()))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Konto nie istnieje.")));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest body, Authentication authentication) {
        if (body == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Brak danych."));
        }
        try {
            UserAccount user = userRepository.findByUsernameIgnoreCase(authentication.getName()).orElseThrow();
            AuthenticationService.Account updated = authenticationService.changeTemporaryPassword(
                    user.getId(),
                    body.temporaryPassword(),
                    body.newPassword()
            );
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }
}