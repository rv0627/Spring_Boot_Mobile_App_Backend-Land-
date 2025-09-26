package com.rv.land.controller;

import com.rv.land.dto.*;
import com.rv.land.model.User;
import com.rv.land.service.UserService;
import com.rv.land.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.client.RestTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest request) {
        try {
            User user = userService.registerUser(request.getName(), request.getPhone(), request.getEmail(), request.getPassword());
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(new ArrayList<>())
                .build();
            String jwt = jwtUtil.generateToken(userDetails);
            JwtResponse response = new JwtResponse(jwt, user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getProfileImageUrl());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.getUserByPhone(request.getPhone());
            if (user == null) {
                return ResponseEntity.badRequest().body("Invalid phone or password");
            }
            // Check password
            org.springframework.security.crypto.password.PasswordEncoder encoder = passwordEncoder;
            if (!encoder.matches(request.getPassword(), user.getPasswordHash())) {
                return ResponseEntity.badRequest().body("Invalid phone or password");
            }
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getPhone())
                .password(user.getPasswordHash())
                .authorities(new ArrayList<>())
                .build();
            String jwt = jwtUtil.generateToken(userDetails);
            JwtResponse response = new JwtResponse(jwt, user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getProfileImageUrl());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login failed");
        }
    }

    @PostMapping("/social-login")
    public ResponseEntity<?> socialLogin(@RequestBody SocialLoginRequest request) {
        try {
            String provider = request.getProvider();
            String token = request.getToken();
            String email = null;
            String name = null;
            String providerId = null;
            if (provider.equalsIgnoreCase("google")) {
                // Verify Google token
                RestTemplate restTemplate = new RestTemplate();
                String url = "https://oauth2.googleapis.com/tokeninfo?id_token=" + token;
                var response = restTemplate.getForObject(url, java.util.Map.class);
                if (response == null || response.get("email") == null) {
                    return ResponseEntity.badRequest().body("Invalid Google token");
                }
                email = (String) response.get("email");
                name = (String) response.getOrDefault("name", "Google User");
                providerId = (String) response.get("sub");
            } else if (provider.equalsIgnoreCase("facebook")) {
                // Verify Facebook token
                RestTemplate restTemplate = new RestTemplate();
                String url = "https://graph.facebook.com/me?fields=id,name,email&access_token=" + token;
                var response = restTemplate.getForObject(url, java.util.Map.class);
                if (response == null || response.get("email") == null) {
                    return ResponseEntity.badRequest().body("Invalid Facebook token");
                }
                email = (String) response.get("email");
                name = (String) response.getOrDefault("name", "Facebook User");
                providerId = (String) response.get("id");
            } else {
                return ResponseEntity.badRequest().body("Unsupported provider");
            }
            // Find or create user
            User user = userService.getUserByEmail(email);
            if (user == null) {
                user = new User();
                user.setEmail(email);
                user.setName(name);
                user.setProvider(User.Provider.valueOf(provider.toUpperCase()));
                user.setProviderId(providerId);
                user = userService.save(user);
            }
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash() != null ? user.getPasswordHash() : "")
                .authorities(new ArrayList<>())
                .build();
            String jwt = jwtUtil.generateToken(userDetails);
            JwtResponse jwtResponse = new JwtResponse(jwt, user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getProfileImageUrl());
            return ResponseEntity.ok(jwtResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Social login failed");
        }
    }
}
