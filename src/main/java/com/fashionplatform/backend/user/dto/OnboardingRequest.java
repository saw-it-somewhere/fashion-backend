package com.fashionplatform.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class OnboardingRequest {
    @NotBlank(message = "Gender preference is required")
    private String gender;

    private String sizeSystem = "EU";
    private String topSize;
    private String bottomSize;
    private String shoeSize;
    private List<String> preferredStyles;
    private List<String> favoriteColors;
    private String priceTier;
}