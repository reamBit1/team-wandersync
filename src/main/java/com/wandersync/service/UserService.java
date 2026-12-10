package com.wandersync.service;

import com.wandersync.DuplicateEmailException;
import com.wandersync.User;
import com.wandersync.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.NoSuchElementException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** FR-01 + FR-13. Throws DuplicateEmailException if the email is taken (case-insensitive). */
    @Transactional
    public User register(String displayName, String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists.");
        }
        User user = new User(normalizedEmail, passwordEncoder.encode(rawPassword), displayName.trim());
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // two people registering the same email at the same moment: the DB unique key is the final guard
            throw new DuplicateEmailException("An account with this email already exists.");
        }
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
    }

    /** FR-14 */
    @Transactional
    public User updateDisplayName(Long userId, String displayName) {
        User user = getById(userId);
        user.setDisplayName(displayName.trim());
        return user;
    }
}
