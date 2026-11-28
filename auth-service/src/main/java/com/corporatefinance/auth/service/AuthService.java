package com.corporatefinance.auth.service;

import com.corporatefinance.auth.dto.AuthResponse;
import com.corporatefinance.auth.dto.LoginRequest;
import com.corporatefinance.auth.dto.RegisterRequest;
import com.corporatefinance.auth.exception.InvalidCredentialsException;
import com.corporatefinance.auth.exception.UserAlreadyExistsException;
import com.corporatefinance.auth.model.AppUser;
import com.corporatefinance.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new UserAlreadyExistsException("Username already taken: " + req.username());
        }
        AppUser saved = users.save(new AppUser(req.username(), encoder.encode(req.password()), "USER"));
        return toResponse(saved);
    }

    public AuthResponse login(LoginRequest req) {
        AppUser user = users.findByUsername(req.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));
        if (!encoder.matches(req.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(AppUser user) {
        String token = jwt.generateToken(user.getUsername(), user.getRole());
        return new AuthResponse(token, "Bearer", jwt.getExpirationSeconds(), user.getUsername(), user.getRole());
    }
}
