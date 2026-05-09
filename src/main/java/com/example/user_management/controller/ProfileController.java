package com.example.user_management.controller;

import com.example.user_management.model.User;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // ================= GET MY PROFILE =================
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {

            // ❌ STEP 1: TOKEN CHECK
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Missing or invalid token"));
            }

            // ❌ STEP 2: EXTRACT TOKEN
            String token = authHeader.substring(7);

            String email;
            try {
                email = jwtUtil.extractEmail(token);
            } catch (Exception e) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Invalid token"));
            }

            if (email == null || email.isEmpty()) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Token does not contain email"));
            }

            // ❌ STEP 3: FIND USER
            User user = userRepository.findByEmailIgnoreCase(email);

            if (user == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "User not found"));
            }

            // ❌ STEP 4: SAFE RESPONSE (NEVER RETURN PASSWORD)
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("verified", user.isVerified());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Server error", "error", e.getMessage()));
        }
    }
}