package com.codewithmosh.store.security;

import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class AuthHelper {

    private final UserRepository userRepository;

    // Returns the currently logged-in User entity
    public User getCurrentUser() {
        // 1. Get the email from SecurityContext (extracted from JWT)
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        // 2. Load full user from DB using that email
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}