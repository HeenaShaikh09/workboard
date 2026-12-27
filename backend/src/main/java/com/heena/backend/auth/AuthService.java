package com.heena.backend.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.heena.backend.security.JwtService;
import com.heena.backend.user.User;
import com.heena.backend.user.UserRepository;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthDtos.UserResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = users.save(new User(request.name(), email, encoder.encode(request.password())));
        return new AuthDtos.UserResponse(user.getId(), user.getName(), user.getEmail());
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request) {
        User user = users.findByEmail(request.email().toLowerCase())
                .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return new AuthDtos.TokenResponse(jwtService.createToken(user));
    }
}