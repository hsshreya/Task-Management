package com.shreya.tasks.auth.service;

import com.shreya.tasks.auth.dto.AuthDtos;
import com.shreya.tasks.auth.model.User;
import com.shreya.tasks.auth.repository.UserRepository;
import com.shreya.tasks.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (userRepo.existsByEmail(req.getEmail()))
            throw new IllegalArgumentException("Email already registered");

        User user = userRepo.save(User.builder()
                .email(req.getEmail())
                .password(encoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .build());
        return toAuthResponse(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        return toAuthResponse((User) auth.getPrincipal());
    }

    public AuthDtos.UserDto validateToken(String token) {
        if (!jwtUtil.isValid(token))
            throw new BadCredentialsException("Invalid or expired token");
        var claims = jwtUtil.parse(token);
        return AuthDtos.UserDto.builder()
                .userId(claims.get("userId", String.class))
                .email(claims.getSubject())
                .fullName(claims.get("fullName", String.class))
                .role(claims.get("role", String.class))
                .build();
    }

    private AuthDtos.AuthResponse toAuthResponse(User user) {
        return AuthDtos.AuthResponse.builder()
                .token(jwtUtil.generateToken(user))
                .userId(user.getId().toString())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .expiresIn(86400)
                .build();
    }
}
