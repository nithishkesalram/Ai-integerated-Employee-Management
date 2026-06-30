package com.example.employeeai.auth.dto;

import com.example.employeeai.security.UserRole;

public record AuthResponse(
        String token,
        String tokenType,
        UserProfile user
) {
    public record UserProfile(Long id, String name, String email, UserRole role) {
    }
}
