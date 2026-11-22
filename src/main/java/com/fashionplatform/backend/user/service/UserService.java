package com.fashionplatform.backend.user.service;

import com.fashionplatform.backend.common.exception.ApiException;
import com.fashionplatform.backend.user.dto.OnboardingRequest;
import com.fashionplatform.backend.user.dto.UpdateProfileRequest;
import com.fashionplatform.backend.user.dto.UserProfileResponse;
import com.fashionplatform.backend.user.entity.User;
import com.fashionplatform.backend.user.entity.UserPreference;
import com.fashionplatform.backend.user.repository.UserPreferenceRepository;
import com.fashionplatform.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository preferenceRepository;

    public UserProfileResponse getCurrentUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        UserPreference pref = preferenceRepository.findByUserId(userId).orElse(null);
        return mapToResponse(user, pref);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request){
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new ApiException("User Not Found", HttpStatus.NOT_FOUND));
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getAvatarUrl() != null){
            user.setAvatarUrl(request.getAvatarUrl().trim());
        }

        User savedUser = userRepository.save(user);
        UserPreference pref = preferenceRepository.findByUserId(userId).orElse(null);
        return  mapToResponse(savedUser, pref);
    }

    @Transactional
    public UserProfileResponse saveOnboardingPreferences(Long userId, OnboardingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User Not Found", HttpStatus.NOT_FOUND));
        UserPreference preference = preferenceRepository.findByUserId(userId)
                .orElse(UserPreference.builder().user(user).build());
        preference.setGender(request.getGender());
        preference.setSizeSystem(request.getSizeSystem() != null ? request.getSizeSystem() : "EU");
        preference.setTopSize(request.getTopSize());
        preference.setBottomSize(request.getBottomSize());
        preference.setShoeSize(request.getShoeSize());
        preference.setPreferredStyles(request.getPreferredStyles());
        preference.setFavoriteColors(request.getFavoriteColors());
        preference.setPriceTier(request.getPriceTier());

        UserPreference savedPref = preferenceRepository.save(preference);

        user.setHasCompletedOnboarding(true);
        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser, savedPref);
    }

    private UserProfileResponse mapToResponse(User user, UserPreference pref){

        UserProfileResponse.PreferencesDto prefDto = null;
        if (pref != null){
            prefDto = UserProfileResponse.PreferencesDto.builder()
                    .gender(pref.getGender())
                    .sizeSystem(pref.getSizeSystem())
                    .topSize(pref.getTopSize())
                    .bottomSize(pref.getBottomSize())
                    .shoeSize(pref.getShoeSize())
                    .preferredStyles(pref.getPreferredStyles())
                    .favoriteColors(pref.getFavoriteColors())
                    .priceTier(pref.getPriceTier())
                    .build();
        }

        return UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .hasCompletedOnboarding(user.getHasCompletedOnboarding())
                .preferences(prefDto)
                .build();
    }
}
