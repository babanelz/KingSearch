package com.kingsearch.supreme.service;

import com.kingsearch.supreme.UserRepository;
import com.kingsearch.supreme.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {

        if (user.getFullName() == null ||
                user.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (user.getEmail() == null ||
                user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email or username is required.");
        }

        if (user.getPhoneNumber() == null ||
                user.getPhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        if (user.getPassword() == null ||
                user.getPassword().length() < 6) {
            throw new IllegalArgumentException(
                    "Password must be at least 6 characters."
            );
        }

        String email = user.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email or username already exists."
            );
        }

        user.setFullName(user.getFullName().trim());
        user.setEmail(email);
        user.setPhoneNumber(user.getPhoneNumber().trim());

        String hashedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(hashedPassword);
        user.setRole("USER");

        return userRepository.save(user);
    }
    public User login(String email) {

        User user = userRepository.findByEmail(email);

        return user;
    }

    public boolean passwordMatches(User user, String rawPassword) {

        String storedPassword = user.getPassword();

        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {

            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        if (storedPassword.equals(rawPassword)) {

            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);

            return true;
        }

        return false;
    }
}