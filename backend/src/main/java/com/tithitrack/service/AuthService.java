package com.tithitrack.service;

import com.tithitrack.dto.AuthResponse;
import com.tithitrack.dto.LoginRequest;
import com.tithitrack.dto.RegisterRequest;
import com.tithitrack.entity.User;
import com.tithitrack.exception.BadRequestException;
import com.tithitrack.exception.ConflictException;
import com.tithitrack.repository.UserRepository;
import com.tithitrack.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User saved = userRepository.save(user);
        log.info("Registered new user id={}", saved.getId());

        String token = jwtService.generateToken(saved.getId(), saved.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(toUserDto(saved))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Failed login attempt for user id={}", user.getId());
            throw new BadCredentialsException("Invalid email or password");
        }

        log.info("Successful login for user id={}", user.getId());
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return AuthResponse.builder()
                .token(token)
                .user(toUserDto(user))
                .build();
    }

    public AuthResponse.UserDto getCurrentUser(User user) {
        return toUserDto(user);
    }

    private AuthResponse.UserDto toUserDto(User user) {
        return AuthResponse.UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .build();
    }
}
