package com.klef.user.service;

import com.klef.user.dto.AuthResponse;
import com.klef.user.dto.LoginRequest;
import com.klef.user.dto.RegisterRequest;
import com.klef.user.dto.UpdateProfileRequest;
import com.klef.user.dto.UserProfileResponse;

public interface AuthService
{
    String register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    // Return full profile of the currently authenticated user
    UserProfileResponse getProfile(String email);

    // Update mutable fields of the currently authenticated user
    UserProfileResponse updateProfile(String email, UpdateProfileRequest request);

    // Return full profile for any userId (admin / service-to-service)
    UserProfileResponse getUserById(Long userId);

    // Soft-delete: set active = false
    String deactivateUser(Long userId);
}
