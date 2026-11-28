package com.klef.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.klef.user.dto.AuthResponse;
import com.klef.user.dto.LoginRequest;
import com.klef.user.dto.RegisterRequest;
import com.klef.user.dto.UpdateProfileRequest;
import com.klef.user.dto.UserProfileResponse;
import com.klef.user.entity.User;
import com.klef.user.repository.UserRepository;
import com.klef.user.security.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService
{
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // =========================================================
    // REGISTER
    // =========================================================
    @Override
    public String register(RegisterRequest request)
    {
        if (userRepository.findByEmail(request.getEmail()).isPresent())
        {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email already registered"
            );
        }

        User user = new User();
        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setActive(true);
        userRepository.save(user);

        return "Registration successful";
    }

    // =========================================================
    // LOGIN
    // =========================================================
    @Override
    public AuthResponse login(LoginRequest request)
    {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
        {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Load UserDetails so JwtUtil can read authorities
        org.springframework.security.core.userdetails.UserDetails userDetails =
                userService.loadUserByUsername(user.getEmail());

        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, user.getEmail(), user.getRole());
    }

    // =========================================================
    // GET PROFILE
    // =========================================================
    @Override
    public UserProfileResponse getProfile(String email)
    {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
        return new UserProfileResponse(
                user.getId(),
                user.getFullname(),
                user.getEmail(),
                user.getRole()
        );
    }

    // =========================================================
    // UPDATE PROFILE
    // =========================================================
    @Override
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request)
    {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if (request.getFullname() != null && !request.getFullname().isBlank())
        {
            user.setFullname(request.getFullname());
        }

        userRepository.save(user);

        return new UserProfileResponse(
                user.getId(),
                user.getFullname(),
                user.getEmail(),
                user.getRole()
        );
    }

    // =========================================================
    // GET USER BY ID
    // =========================================================
    @Override
    public UserProfileResponse getUserById(Long userId)
    {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with id: " + userId
                ));
        return new UserProfileResponse(
                user.getId(),
                user.getFullname(),
                user.getEmail(),
                user.getRole()
        );
    }

    // =========================================================
    // DEACTIVATE USER (soft-delete)
    // =========================================================
    @Override
    public String deactivateUser(Long userId)
    {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with id: " + userId
                ));

        user.setActive(false);
        userRepository.save(user);

        return "User account deactivated successfully";
    }
}
