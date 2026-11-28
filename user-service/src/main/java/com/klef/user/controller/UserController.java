package com.klef.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.klef.user.dto.AuthResponse;
import com.klef.user.dto.LoginRequest;
import com.klef.user.dto.RegisterRequest;
import com.klef.user.dto.UpdateProfileRequest;
import com.klef.user.dto.UserProfileResponse;
import com.klef.user.service.AuthService;

@RestController
@RequestMapping("/user")
public class UserController
{
    @Autowired
    private AuthService authService;

    // =========================================================
    // REGISTER
    // =========================================================
    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request)
    {
        return authService.register(request);
    }

    // =========================================================
    // LOGIN
    // =========================================================
    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request)
    {
        return authService.login(request);
    }

    // =========================================================
    // GET CURRENT USER PROFILE  (protected)
    // =========================================================
    @GetMapping("/profile")
    public UserProfileResponse profile()
    {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return authService.getProfile(email);
    }

    // =========================================================
    // UPDATE CURRENT USER PROFILE  (protected)
    // =========================================================
    @PutMapping("/profile")
    public UserProfileResponse updateProfile(@RequestBody UpdateProfileRequest request)
    {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return authService.updateProfile(email, request);
    }

    // =========================================================
    // GET USER BY ID  (admin / service-to-service)
    // =========================================================
    @GetMapping("/{userId}")
    public UserProfileResponse getUserById(@PathVariable Long userId)
    {
        return authService.getUserById(userId);
    }

    // =========================================================
    // DEACTIVATE USER  (soft-delete)
    // =========================================================
    @DeleteMapping("/{userId}")
    public String deactivateUser(@PathVariable Long userId)
    {
        return authService.deactivateUser(userId);
    }
}
