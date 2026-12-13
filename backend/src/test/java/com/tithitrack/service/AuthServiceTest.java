package com.tithitrack.service;

import com.tithitrack.dto.AuthResponse;
import com.tithitrack.dto.LoginRequest;
import com.tithitrack.dto.RegisterRequest;
import com.tithitrack.entity.User;
import com.tithitrack.exception.BadRequestException;
import com.tithitrack.exception.ConflictException;
import com.tithitrack.repository.UserRepository;
import com.tithitrack.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    @InjectMocks private AuthService authService;

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Rohan Sharma");
        req.setEmail("rohan@example.com");
        req.setPassword("Secret123");
        req.setConfirmPassword("Secret123");

        when(userRepository.existsByEmailIgnoreCase("rohan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtService.generateToken(1L, "rohan@example.com")).thenReturn("jwt-token");

        AuthResponse res = authService.register(req);
        assertThat(res.getToken()).isEqualTo("jwt-token");
        assertThat(res.getUser().getEmail()).isEqualTo("rohan@example.com");
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Rohan");
        req.setEmail("rohan@example.com");
        req.setPassword("Secret123");
        req.setConfirmPassword("Secret123");

        when(userRepository.existsByEmailIgnoreCase("rohan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void register_passwordMismatch_throwsBadRequest() {
        RegisterRequest req = new RegisterRequest();
        req.setPassword("Secret123");
        req.setConfirmPassword("Other123");

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void login_success() {
        LoginRequest req = new LoginRequest();
        req.setEmail("rohan@example.com");
        req.setPassword("Secret123");

        User user = User.builder().id(1L).name("Rohan").email("rohan@example.com").password("hashed").build();
        when(userRepository.findByEmailIgnoreCase("rohan@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Secret123", "hashed")).thenReturn(true);
        when(jwtService.generateToken(1L, "rohan@example.com")).thenReturn("jwt-token");

        AuthResponse res = authService.login(req);
        assertThat(res.getToken()).isEqualTo("jwt-token");
    }

    @Test
    void login_wrongPassword_throwsBadCredentials() {
        LoginRequest req = new LoginRequest();
        req.setEmail("rohan@example.com");
        req.setPassword("Wrong123");

        User user = User.builder().id(1L).name("Rohan").email("rohan@example.com").password("hashed").build();
        when(userRepository.findByEmailIgnoreCase("rohan@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Wrong123", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BadCredentialsException.class);
    }
}
