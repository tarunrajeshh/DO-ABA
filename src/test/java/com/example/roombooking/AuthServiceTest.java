package com.example.roombooking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class AuthServiceTest {
    private UserRepository users;
    private PasswordEncoder encoder;
    private AuthService auth;

    @BeforeEach void setUp() {
        users = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        auth = new AuthService(users, encoder);
    }

    @Test void registersCustomerAndCreatesAuthenticatedSession() {
        when(users.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(encoder.encode("secret123")).thenReturn("hashed");
        when(users.save(any(UserAccount.class))).thenAnswer(call -> call.getArgument(0));

        Map<String, Object> result = auth.register("New User", " NEW@example.com ", "secret123");

        assertEquals("new@example.com", result.get("email"));
        assertEquals("CUSTOMER", result.get("role"));
        assertTrue(result.get("token") instanceof String);
        assertEquals("new@example.com", auth.requireUser((String) result.get("token")).getEmail());
        verify(users).save(argThat(user -> user.getEmail().equals("new@example.com") && user.getPassword().equals("hashed")));
    }

    @Test void rejectsDuplicateEmail() {
        when(users.existsByEmailIgnoreCase("a@example.com")).thenReturn(true);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> auth.register("A", "a@example.com", "secret"));
        assertEquals(409, error.getStatusCode().value());
        verify(users, never()).save(any());
    }

    @Test void loginValidatesPasswordAndLogoutRevokesSession() {
        UserAccount account = new UserAccount("A", "a@example.com", "hashed", "CUSTOMER");
        when(users.findByEmailIgnoreCase("a@example.com")).thenReturn(Optional.of(account));
        when(encoder.matches("secret", "hashed")).thenReturn(true);
        String token = (String) auth.login("a@example.com", "secret").get("token");
        assertEquals("a@example.com", auth.requireUser(token).getEmail());
        auth.logout(token);
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> auth.requireUser(token));
        assertEquals(401, error.getStatusCode().value());
    }

    @Test void customerCannotUseAdminAccess() {
        UserAccount customer = new UserAccount("A", "a@example.com", "hashed", "CUSTOMER");
        when(users.findByEmailIgnoreCase("a@example.com")).thenReturn(Optional.of(customer));
        when(encoder.matches("secret", "hashed")).thenReturn(true);
        String token = (String) auth.login("a@example.com", "secret").get("token");
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> auth.requireAdmin(token));
        assertEquals(403, error.getStatusCode().value());
    }
}
