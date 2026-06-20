package com.dsaprep.backend.controller;

import com.dsaprep.backend.entity.User;
import com.dsaprep.backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    private Long getUserId(Authentication authentication) {
        return (Long) authentication.getCredentials();
    }

    @GetMapping
    public ResponseEntity<?> getUserProfile(Authentication authentication) {
        try {
            User user = userService.getProfile(getUserId(authentication));
            return ResponseEntity.ok(buildUserResponse(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping
    public ResponseEntity<?> updateUserProfile(Authentication authentication, @Valid @RequestBody ProfileUpdateRequest request) {
        try {
            User user = userService.updateProfile(
                    getUserId(authentication),
                    request.getName(),
                    request.getEmail(),
                    request.getRole(),
                    request.getBio(),
                    request.getProfilePic()
            );
            return ResponseEntity.ok(buildUserResponse(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/password")
    public ResponseEntity<?> updateUserPassword(Authentication authentication, @Valid @RequestBody PasswordUpdateRequest request) {
        try {
            userService.updatePassword(
                    getUserId(authentication),
                    request.getCurrentPassword(),
                    request.getNewPassword()
            );
            return ResponseEntity.ok(Map.of("message", "Password updated successfully!"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", user.getName());
        userMap.put("email", user.getEmail());
        userMap.put("role", user.getRole());
        userMap.put("bio", user.getBio());
        userMap.put("profilePic", user.getProfilePic());
        return userMap;
    }

    @Data
    public static class ProfileUpdateRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        private String email;

        private String role;
        private String bio;
        private String profilePic;
    }

    @Data
    public static class PasswordUpdateRequest {
        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "New password must be at least 6 characters")
        private String newPassword;
    }
}
