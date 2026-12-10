package com.wandersync;

import com.wandersync.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository repo;
    final PasswordEncoder encoder = new BCryptPasswordEncoder();
    UserService service;

    @BeforeEach
    void setUp() { service = new UserService(repo, encoder); }

    @Test
    void registerNormalizesEmailAndHashesPassword() {
        when(repo.existsByEmailIgnoreCase("ream@example.com")).thenReturn(false);
        when(repo.saveAndFlush(any(User.class))).thenAnswer(i -> i.getArgument(0));

        service.register("  Ream ", "  Ream@Example.com ", "secret123");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(repo).saveAndFlush(captor.capture());
        User saved = captor.getValue();
        assertEquals("ream@example.com", saved.getEmail());
        assertEquals("Ream", saved.getDisplayName());
        assertNotEquals("secret123", saved.getPasswordHash());
        assertTrue(encoder.matches("secret123", saved.getPasswordHash()));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(repo.existsByEmailIgnoreCase("ream@example.com")).thenReturn(true);
        assertThrows(DuplicateEmailException.class,
                () -> service.register("Ream", "REAM@example.com", "secret123"));
        verify(repo, never()).saveAndFlush(any());
    }
}
