package com.fashionplatform.backend.user.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String fullName;
    private String email;
    private String avatarUrl;
    private String role;
    private Boolean hasCompletedOnboarding;
    private PreferencesDto preferences;

    @Data
    @Builder
    public static class PreferencesDto {
        private String gender;
        private String sizeSystem;
        private String topSize;
        private String bottomSize;
        private String shoeSize;
        private List<String> preferredStyles;
        private List<String> favoriteColors;
        private String priceTier;
    }
}