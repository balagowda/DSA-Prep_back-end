package com.dsaprep.backend.service;

import com.dsaprep.backend.entity.Problem;
import com.dsaprep.backend.entity.Topic;
import com.dsaprep.backend.entity.User;
import com.dsaprep.backend.repository.ProblemRepository;
import com.dsaprep.backend.repository.TopicRepository;
import com.dsaprep.backend.repository.UserRepository;
import com.dsaprep.backend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final ProblemRepository problemRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public Map<String, Object> register(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email address is already in use.");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role("")
                .bio("")
                .profilePic("")
                .build();

        User savedUser = userRepository.save(user);

        // Seed default topics
        Topic arrayTopic = topicRepository.save(Topic.builder().name("Array").user(savedUser).build());
        //topicRepository.save(Topic.builder().name("Sliding Window").user(savedUser).build());
        //topicRepository.save(Topic.builder().name("Backtracking").user(savedUser).build());

        // Seed Two Sum problem
        Map<String, String> descriptions = new HashMap<>();
        descriptions.put("Array", "Use a HashMap to store the numbers you've seen so far to achieve O(n) time complexity.");
        problemRepository.save(Problem.builder()
                .number("1")
                .name("Two Sum")
                .link("https://leetcode.com/problems/two-sum/")
                .solved(false)
                .tags(new ArrayList<>(Arrays.asList("Array")))
                .descriptions(descriptions)
                .user(savedUser)
                .build());

        String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getEmail());

        return buildAuthResponse(token, savedUser);
    }

    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        return buildAuthResponse(token, user);
    }

    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    @Transactional
    public User updateProfile(Long userId, String name, String email, String role, String bio, String profilePic) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        // If email changes, check uniqueness
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email address is already in use.");
        }

        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        user.setBio(bio);
        if (profilePic != null) {
            user.setProfilePic(profilePic);
        }

        return userRepository.save(user);
    }

    @Transactional
    public void updatePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private Map<String, Object> buildAuthResponse(String token, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("name", user.getName());
        userMap.put("email", user.getEmail());
        userMap.put("role", user.getRole());
        userMap.put("bio", user.getBio());
        userMap.put("profilePic", user.getProfilePic());
        response.put("user", userMap);

        return response;
    }
}
