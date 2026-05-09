package com.example.user_management.controller;

import com.example.user_management.model.User;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.utils.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // ================= REGISTER =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        if (user.getName() == null || user.getEmail() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields required"));
        }

        user.setEmail(user.getEmail().trim().toLowerCase());

        User existing = userRepository.findByEmailIgnoreCase(user.getEmail());
        if (existing != null) {
            return ResponseEntity.badRequest().body(Map.of("message", "User already exists"));
        }

        String otp = String.valueOf((int)(Math.random() * 9000) + 1000);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setOtp(otp);
        user.setVerified(false);
        user.setRole("STUDENT");

        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Registered Successfully",
                "otp", otp
        ));
    }

    // ================= VERIFY =================
    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, String> req) {

        String email = req.get("email");
        String otp = req.get("otp");

        User user = userRepository.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        if (!otp.equals(user.getOtp())) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid OTP"));
        }

        user.setVerified(true);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "OTP Verified"));
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        User dbUser = userRepository.findByEmailIgnoreCase(user.getEmail());

        if (dbUser == null) {
            return ResponseEntity.status(401).body(Map.of("message", "User not found"));
        }

        if (!passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("message", "Wrong password"));
        }

        if (!dbUser.isVerified()) {
            return ResponseEntity.status(403).body(Map.of("message", "Verify OTP first"));
        }

        String token = jwtUtil.generateToken(dbUser.getEmail());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "role", dbUser.getRole(),
                "name", dbUser.getName()
        ));
    }

    // ================= PROFILE (FIXED) =================
    @GetMapping("/profile/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String auth) {

        if (auth == null || !auth.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("message", "No token"));
        }

        String token = auth.substring(7);
        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmailIgnoreCase(email);

        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("message", "User not found"));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("name", user.getName());
        res.put("email", user.getEmail());
        res.put("role", user.getRole());
        res.put("verified", user.isVerified());

        return ResponseEntity.ok(res);
    }

    // ================= ALL USERS =================
    @GetMapping("/all-users")
    public ResponseEntity<?> allUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // ================= RESUME (DUMMY) =================
    @GetMapping("/resume/{email}")
    public ResponseEntity<?> resume(@PathVariable String email) {

        String pdf = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf";

        return ResponseEntity.ok(pdf);
    }
}