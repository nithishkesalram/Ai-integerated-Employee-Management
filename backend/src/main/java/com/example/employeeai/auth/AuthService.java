package com.example.employeeai.auth;

import com.example.employeeai.auth.dto.AuthResponse;
import com.example.employeeai.auth.dto.LoginRequest;
import com.example.employeeai.auth.dto.RegisterRequest;
import com.example.employeeai.exception.ApiException;
import com.example.employeeai.security.AppUser;
import com.example.employeeai.security.JwtService;
import com.example.employeeai.security.UserRepository;
import com.example.employeeai.security.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        AppUser user = new AppUser(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                UserRole.USER
        );
        userRepository.save(user);
        return authResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Bad credentials");
        }
        return authResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse.UserProfile me(String email) {
        AppUser user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return profile(user);
    }

    private AuthResponse authResponse(AppUser user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer", profile(user));
    }

    private AuthResponse.UserProfile profile(AppUser user) {
        return new AuthResponse.UserProfile(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
