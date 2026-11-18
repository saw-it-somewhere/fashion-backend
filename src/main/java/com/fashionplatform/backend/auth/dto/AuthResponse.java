package com.fashionplatform.backend.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String accessToken;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private Boolean hasCompletedOnboarding;
}