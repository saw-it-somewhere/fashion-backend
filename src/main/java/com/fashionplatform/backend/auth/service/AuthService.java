package com.fashionplatform.backend.auth.service;

import com.fashionplatform.backend.auth.dto.AuthResponse;
import com.fashionplatform.backend.auth.dto.LoginRequest;
import com.fashionplatform.backend.auth.dto.RegisterRequest;
import com.fashionplatform.backend.auth.security.JwtService;
import com.fashionplatform.backend.common.exception.ApiException;
import com.fashionplatform.backend.user.entity.AuthProvider;
import com.fashionplatform.backend.user.entity.Role;
import com.fashionplatform.backend.user.entity.User;
import com.fashionplatform.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public record AuthTokens(AuthResponse response, String refreshToken) {}

    public AuthTokens register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("Email is already registered", HttpStatus.BAD_REQUEST);
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .provider(AuthProvider.LOCAL)
                .hasCompletedOnboarding(false)
                .build();

        User savedUser = userRepository.save(user);
        return buildAuthTokens(savedUser);
    }

    public AuthTokens login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        if (user.getProvider() == AuthProvider.GOOGLE || user.getPasswordHash() == null) {
            throw new ApiException("This account uses Google Sign-In. Please login with Google.", HttpStatus.BAD_REQUEST);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }

        return buildAuthTokens(user);
    }

    public AuthTokens refresh(String refreshToken){
        if (refreshToken == null || refreshToken.isBlank()){
            throw new ApiException("Refresh token is missing", HttpStatus.UNAUTHORIZED);
        }

        String email;
        try {
            email = jwtService.extractUsername(refreshToken);
        } catch (Exception e) {
            throw new ApiException("Invalid refresh token", HttpStatus.UNAUTHORIZED);
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.UNAUTHORIZED));

        if (!jwtService.isTokenValid(refreshToken, user.getEmail())) {
            throw new ApiException("Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        return buildAuthTokens(user);

    }

    private AuthTokens buildAuthTokens(User user){
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .hasCompletedOnboarding(user.getHasCompletedOnboarding())
                .build();

        return new AuthTokens(response, refreshToken);
    }
}
