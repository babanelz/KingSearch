package com.kingsearch.supreme.controller;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import java.util.Collections;

import com.kingsearch.supreme.model.User;
import com.kingsearch.supreme.service.UserService;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        try {

            User registeredUser = userService.register(user);

            return ResponseEntity.ok(registeredUser);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Object login(@RequestBody User user, HttpSession session) {

        User existingUser = userService.login(user.getEmail());

        if (existingUser == null) {
            return "User not found";
        }

        if (!userService.passwordMatches(
                existingUser,
                user.getPassword())) {

            return "Wrong password";
        }

        session.setAttribute("loggedInUser", existingUser);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        existingUser.getEmail(),
                        null,
                        Collections.emptyList()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        return existingUser;

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok("Logged out successfully");
    }

}