package com.shreya.tasks.auth;

import com.shreya.tasks.auth.dto.AuthDtos;
import com.shreya.tasks.auth.model.User;
import com.shreya.tasks.auth.repository.UserRepository;
import com.shreya.tasks.auth.security.JwtUtil;
import com.shreya.tasks.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepo;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    @Test
    void register_newUser_returnsToken() {
        var req = new AuthDtos.RegisterRequest("alice@example.com", "secret123", "Alice");
        when(userRepo.existsByEmail(req.getEmail())).thenReturn(false);
        when(encoder.encode(req.getPassword())).thenReturn("$2a$hash");

        User saved = User.builder().id(UUID.randomUUID()).email(req.getEmail())
                .password("$2a$hash").fullName("Alice").role("USER").build();
        when(userRepo.save(any())).thenReturn(saved);
        when(jwtUtil.generateToken(saved)).thenReturn("jwt.token.here");

        AuthDtos.AuthResponse res = authService.register(req);

        assertThat(res.getToken()).isEqualTo("jwt.token.here");
        assertThat(res.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void register_duplicateEmail_throws() {
        var req = new AuthDtos.RegisterRequest("alice@example.com", "secret123", "Alice");
        when(userRepo.existsByEmail(req.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void login_validCredentials_returnsToken() {
        var req = new AuthDtos.LoginRequest("alice@example.com", "secret123");
        User user = User.builder().id(UUID.randomUUID()).email(req.getEmail())
                .password("hashed").fullName("Alice").role("USER").build();
        when(authManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        when(jwtUtil.generateToken(user)).thenReturn("signed.jwt.token");

        AuthDtos.AuthResponse res = authService.login(req);

        assertThat(res.getToken()).isEqualTo("signed.jwt.token");
        assertThat(res.getRole()).isEqualTo("USER");
    }
}
