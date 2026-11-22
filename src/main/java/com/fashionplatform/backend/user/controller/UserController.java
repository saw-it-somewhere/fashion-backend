package com.fashionplatform.backend.user.controller;

import com.fashionplatform.backend.common.response.ApiResponse;
import com.fashionplatform.backend.user.dto.OnboardingRequest;
import com.fashionplatform.backend.user.dto.UpdateProfileRequest;
import com.fashionplatform.backend.user.dto.UserProfileResponse;
import com.fashionplatform.backend.user.entity.User;
import com.fashionplatform.backend.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal User currentsUser
    ) {
       return ResponseEntity.ok(ApiResponse.success(
               userService.getCurrentUserProfile(currentsUser.getId())
       ));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(currentUser.getId(), request)));
    }

    @PostMapping("/onboarding")
    public ResponseEntity<ApiResponse<UserProfileResponse>> completeOnboarding(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody OnboardingRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.saveOnboardingPreferences(currentUser.getId(), request)));
    }
}
