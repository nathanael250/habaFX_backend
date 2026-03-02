package org.haba.habafx.services;

import org.haba.habafx.dto.requests.LoginRequest;
import org.haba.habafx.dto.responses.LoginResponse;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.UnauthorizedException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.UserRepository;
import org.haba.habafx.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository, 
                      JwtTokenProvider jwtTokenProvider,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.getIsActive()) {
            throw new UnauthorizedException("User account is inactive");
        }

        // Validate password
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new ValidationException("Password is required");
        }

        // Verify password
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new UnauthorizedException("User account has no password set. Please contact administrator.");
        }

        // Check password using BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId(), user.getIsSuperAdmin());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setIsSuperAdmin(user.getIsSuperAdmin());

        return response;
    }

    public User validateToken(String token) {
        if (!jwtTokenProvider.validateToken(token)) {
            throw new UnauthorizedException("Invalid or expired token");
        }

        String email = jwtTokenProvider.getEmailFromToken(token);
        // Use findByEmailWithRoles to eagerly fetch roles to avoid lazy loading issues
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        
        return user;
    }
}
