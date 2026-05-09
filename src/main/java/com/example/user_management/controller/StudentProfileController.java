package com.example.user_management.controller;

import com.example.user_management.model.StudentProfile;
import com.example.user_management.model.User;
import com.example.user_management.service.StudentProfileService;
import com.example.user_management.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/student")
@CrossOrigin("*")
public class StudentProfileController {

    @Autowired
    private StudentProfileService service;

    @Autowired
    private UserService userService;

    // ================= CREATE PROFILE =================

    @PostMapping("/create")
    public StudentProfile createProfile(
            @RequestBody StudentProfile profile,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        if (userId == null) {
            userId = 1L;
        }

        profile.setUserId(userId);

        return service.saveOrUpdateProfile(profile);
    }

    // ================= VIEW LOGGED IN PROFILE =================

    @GetMapping("/profile")
    public StudentProfile getProfile(
            Authentication authentication) {

        Long userId = getUserId(authentication);

        if (userId == null) {
            userId = 1L;
        }

        Optional<StudentProfile> profile =
                service.getByUserId(userId);

        return profile.orElse(null);
    }

    // ================= GET ALL STUDENTS =================

    @GetMapping("/all")
    public List<StudentProfile> getAllProfiles() {

        return service.getAllProfiles();
    }

    // ================= GET STUDENT BY ID =================

    @GetMapping("/{id}")
    public StudentProfile getProfileById(
            @PathVariable Long id) {

        StudentProfile profile =
                service.getProfileById(id);

        if (profile == null) {
            throw new RuntimeException("User not found");
        }

        return profile;
    }

    // ================= UPDATE PROFILE =================

    @PutMapping("/{id}")
    public StudentProfile updateProfile(
            @PathVariable Long id,
            @RequestBody StudentProfile profile) {

        profile.setId(id);

        if (profile.getUserId() == null) {
            profile.setUserId(1L);
        }

        return service.saveOrUpdateProfile(profile);
    }

    // ================= DELETE PROFILE =================

    @DeleteMapping("/{id}")
    public String deleteProfile(
            @PathVariable Long id) {

        service.deleteProfile(id);

        return "Deleted successfully";
    }

    // ================= UPLOAD RESUME =================

    @PostMapping("/upload")
    public String uploadResume(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        try {

            // CREATE uploads FOLDER

            String uploadDir = "uploads/";

            Files.createDirectories(
                    Paths.get(uploadDir)
            );

            // FILE NAME

            String fileName =
                    System.currentTimeMillis()
                            + "_"
                            + file.getOriginalFilename();

            // FILE PATH

            Path path = Paths.get(
                    uploadDir + fileName
            );

            // SAVE FILE

            Files.write(
                    path,
                    file.getBytes()
            );

            // GET USER ID

            Long userId =
                    getUserId(authentication);

            if (userId == null) {
                return "User not found";
            }

            // GET PROFILE

            Optional<StudentProfile> optional =
                    service.getByUserId(userId);

            if (optional.isPresent()) {

                StudentProfile profile =
                        optional.get();

                // SAVE PUBLIC URL

                profile.setResumeLink(
                        "http://localhost:8080/"
                                + fileName
                );

                service.saveOrUpdateProfile(profile);

                return "Resume Uploaded Successfully";
            }

            return "Profile not found";

        } catch (Exception e) {

            e.printStackTrace();

            return "Upload failed";
        }
    }

    // ================= HELPER METHOD =================

    private Long getUserId(
            Authentication authentication) {

        try {

            if (authentication != null) {

                String email =
                        authentication.getName();

                User user =
                        userService.getUserByEmail(email);

                if (user != null) {
                    return user.getId();
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "Authentication Error: "
                            + e.getMessage()
            );
        }

        return null;
    }
}