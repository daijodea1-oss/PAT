package com.example.user_management.controller;

import com.example.user_management.model.User;
import com.example.user_management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/password")
public class PasswordController {

    @Autowired
    private UserRepository userRepository;

    @RequestMapping(value = {"/forgot", "/forgotPassword", "/forgot-password", "/"}, method = {RequestMethod.POST, RequestMethod.GET})
    public String forgotPassword(@RequestBody(required = false) User userRequest, @RequestParam(required = false) String email) {
        String finalEmail = email;
        if (finalEmail == null && userRequest != null) {
            finalEmail = userRequest.getEmail();
        }

        if (finalEmail == null || finalEmail.isEmpty()) {
            return "Email is required";
        }

        User user = userRepository.findByEmail(finalEmail);
        if (user == null) {
            return "User not found";
        }

        String otp = String.valueOf((int)(Math.random() * 9000) + 1000);
        user.setOtp(otp);
        userRepository.save(user);

        System.out.println("OTP sent! Check console.");
        System.out.println("OTP is: " + otp);

        return "OTP sent! Check console.";
    }

    @PostMapping(value = "/verify-otp", consumes = "application/json")
    public String verifyOtpJson(@RequestBody java.util.Map<String, String> payload) {
        return verifyOtpForm(payload.get("email"), payload.get("otp"));
    }

    @PostMapping("/verify-otp")
    public String verifyOtpForm(@RequestParam(required = false) String email, @RequestParam(required = false) String otp) {
        if (email == null || otp == null) return "Email and OTP are required parameters!";

        User user = userRepository.findByEmail(email);
        if (user == null) {
            return "User not found";
        }

        if (user.getOtp() != null && user.getOtp().equals(otp)) {
            user.setOtpVerified(true);
            userRepository.save(user);
            return "OTP verified!";
        }

        return "Invalid OTP";
    }

    @PostMapping(value = "/reset-password", consumes = "application/json")
    public String resetPasswordJson(@RequestBody java.util.Map<String, String> payload) {
        String newPass = payload.get("newPassword");
        if (newPass == null) newPass = payload.get("password");
        return resetPasswordForm(payload.get("email"), newPass);
    }

    @PostMapping("/reset-password")
    public String resetPasswordForm(@RequestParam(required = false) String email, @RequestParam(required = false) String newPassword) {
        if (email == null || newPassword == null) return "Email and newPassword are required parameters!";

        User user = userRepository.findByEmail(email);
        if (user == null) {
            return "User not found";
        }

        if (user.isOtpVerified()) {
            org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
            user.setPassword(encoder.encode(newPassword));
            user.setOtpVerified(false);
            user.setOtp(null); // Clear OTP after use
            userRepository.save(user);
            return "Password reset successful!";
        }

        return "OTP not verified";
    }
}