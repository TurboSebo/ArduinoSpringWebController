package io.github.turbosebo.arduinospringwebcontroller.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

@Component
public class ForcePasswordChangeFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_PATHS = Set.of(
            "/change-password.html",
            "/change-password.js",
            "/styles.css",
            "/api/auth/change-password",
            "/api/auth/me",
            "/api/auth/logout"
    );

    private final UserAccountRepository repository;

    public ForcePasswordChangeFilter(UserAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<UserAccount> accountOpt = repository.findByUsernameIgnoreCase(auth.getName());

        // Jeśli konto zostało usunięte lub zablokowane w trakcie trwania sesji -> wyloguj od razu
        if (accountOpt.isEmpty() || accountOpt.get().isBlocked()) {
            SecurityContextHolder.clearContext();
            var session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            if (request.getRequestURI().startsWith("/api/")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"Sesja wygasła lub konto zostało zablokowane.\"}");
            } else {
                response.sendRedirect("/");
            }
            return;
        }

        // Wymuszenie zmiany tymczasowego hasła
        if (accountOpt.get().isMustChangePassword() && !ALLOWED_PATHS.contains(request.getRequestURI())) {
            if (request.getRequestURI().startsWith("/api/")) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":\"PASSWORD_CHANGE_REQUIRED\",\"message\":\"Wymagana zmiana hasła tymczasowego.\"}");
            } else {
                response.sendRedirect("/change-password.html");
            }
            return;
        }

        filterChain.doFilter(request, response);
    }
}