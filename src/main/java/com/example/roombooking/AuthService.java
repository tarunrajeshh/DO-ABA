package com.example.roombooking;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/** Lightweight in-memory sessions for the local classroom demonstration. */
@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Map<String, UserAccount> sessions = new ConcurrentHashMap<>();

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public Map<String, Object> register(String name, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        UserAccount account = users.save(new UserAccount(name.trim(), normalizedEmail, encoder.encode(password), "CUSTOMER"));
        return createSession(account);
    }

    public Map<String, Object> login(String email, String password) {
        UserAccount account = users.findByEmailIgnoreCase(email.trim())
            .filter(user -> encoder.matches(password, user.getPassword()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return createSession(account);
    }

    public UserAccount requireUser(String token) {
        UserAccount account = token == null ? null : sessions.get(token);
        if (account == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in");
        return account;
    }

    public UserAccount requireAdmin(String token) {
        UserAccount account = requireUser(token);
        if (!"ADMIN".equals(account.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required");
        return account;
    }

    public void logout(String token) {
        if (token != null) sessions.remove(token);
    }

    private Map<String, Object> createSession(UserAccount account) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, account);
        return Map.of("name", account.getName(), "email", account.getEmail(), "role", account.getRole(), "token", token);
    }
}
