package com.klef.user;

import com.klef.user.dto.AuthResponse;
import com.klef.user.dto.LoginRequest;
import com.klef.user.dto.RegisterRequest;
import com.klef.user.dto.UpdateProfileRequest;
import com.klef.user.dto.UserProfileResponse;
import com.klef.user.entity.User;
import com.klef.user.repository.UserRepository;
import com.klef.user.security.JwtUtil;
import com.klef.user.service.AuthServiceImpl;
import com.klef.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * JUnit 5 unit tests for AuthServiceImpl.
 * All dependencies mocked — no Spring context, no H2, no @SpringBootTest.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    //  register

    @Test
    void register_success_returnsSuccessMessage() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("new@example.com");
        req.setPassword("pass123");
        req.setFullname("New User");

        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(new User());

        String result = authService.register(req);

        assertEquals("Registration successful", result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsResponseStatusException() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@example.com");
        req.setPassword("pass123");
        req.setFullname("Someone");

        when(userRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(ResponseStatusException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    //  login

    @Test
    void login_success_returnsAuthResponse() {
        User user = buildUser(1L, "Alice", "alice@example.com", "encodedPwd", "USER");

        LoginRequest req = new LoginRequest();
        req.setEmail("alice@example.com");
        req.setPassword("rawPwd");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("rawPwd", "encodedPwd")).thenReturn(true);

        UserDetails userDetails = buildUserDetails("alice@example.com", "encodedPwd", "ROLE_USER");
        when(userService.loadUserByUsername("alice@example.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("jwt.token.here");

        AuthResponse response = authService.login(req);

        assertEquals("jwt.token.here", response.getToken());
        assertEquals("alice@example.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void login_wrongPassword_throwsResponseStatusException() {
        User user = buildUser(1L, "Alice", "alice@example.com", "encodedPwd", "USER");

        LoginRequest req = new LoginRequest();
        req.setEmail("alice@example.com");
        req.setPassword("wrongPwd");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPwd", "encodedPwd")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> authService.login(req));
    }

    @Test
    void login_unknownEmail_throwsResponseStatusException() {
        LoginRequest req = new LoginRequest();
        req.setEmail("nobody@example.com");
        req.setPassword("pass");

        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> authService.login(req));
    }

    //  getProfile

    @Test
    void getProfile_found_returnsUserProfileResponse() {
        User user = buildUser(5L, "Carol", "carol@example.com", "pwd", "ADMIN");
        when(userRepository.findByEmail("carol@example.com")).thenReturn(Optional.of(user));

        UserProfileResponse profile = authService.getProfile("carol@example.com");

        assertEquals(5L, profile.getId());
        assertEquals("Carol", profile.getFullname());
        assertEquals("carol@example.com", profile.getEmail());
        assertEquals("ADMIN", profile.getRole());
    }

    @Test
    void getProfile_notFound_throwsResponseStatusException() {
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> authService.getProfile("ghost@example.com"));
    }

    //  updateProfile

    @Test
    void updateProfile_success_returnsUpdatedProfileResponse() {
        User user = buildUser(2L, "OldName", "update@example.com", "pwd", "USER");
        when(userRepository.findByEmail("update@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setFullname("NewName");

        UserProfileResponse response = authService.updateProfile("update@example.com", req);

        assertEquals("NewName", response.getFullname());
        assertEquals("update@example.com", response.getEmail());
    }

    @Test
    void updateProfile_notFound_throwsResponseStatusException() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setFullname("SomeName");

        assertThrows(ResponseStatusException.class,
                () -> authService.updateProfile("missing@example.com", req));
    }

    //  getUserById

    @Test
    void getUserById_found_returnsUserProfileResponse() {
        User user = buildUser(1L, "Dave", "dave@example.com", "pwd", "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserProfileResponse response = authService.getUserById(1L);

        assertEquals(1L, response.getId());
        assertEquals("dave@example.com", response.getEmail());
    }

    @Test
    void getUserById_notFound_throwsResponseStatusException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> authService.getUserById(99L));
    }

    //  deactivateUser

    @Test
    void deactivateUser_success_returnsSuccessMessage() {
        User user = buildUser(1L, "Eve", "eve@example.com", "pwd", "USER");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        String result = authService.deactivateUser(1L);

        assertEquals("User account deactivated successfully", result);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deactivateUser_notFound_throwsResponseStatusException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> authService.deactivateUser(99L));
    }

    //  helpers

    private User buildUser(Long id, String name, String email, String password, String role) {
        User user = new User();
        user.setId(id);
        user.setFullname(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        user.setActive(true);
        return user;
    }

    private UserDetails buildUserDetails(String email, String password, String authority) {
        return new org.springframework.security.core.userdetails.User(
                email, password,
                Collections.singletonList(new SimpleGrantedAuthority(authority)));
    }
}
