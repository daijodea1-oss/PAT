package com.example.user_management.service;

import com.example.user_management.model.StudentProfile;
import com.example.user_management.repository.StudentProfileRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentProfileService {

    @Autowired
    private StudentProfileRepository repository;

    // ================= SAVE OR UPDATE =================
    public StudentProfile saveOrUpdateProfile(StudentProfile profile) {

        if (profile.getUserId() == null) {
            throw new RuntimeException("UserId missing");
        }

        Optional<StudentProfile> existing =
                repository.findByUserId(profile.getUserId());

        if (existing.isPresent()) {

            StudentProfile old = existing.get();

            old.setFullName(profile.getFullName());
            old.setCollege(profile.getCollege());
            old.setBranch(profile.getBranch());
            old.setCgpa(profile.getCgpa());
            old.setSkills(profile.getSkills());
            old.setTenthPercentage(profile.getTenthPercentage());
            old.setTwelfthPercentage(profile.getTwelfthPercentage());
            old.setGraduationCollege(profile.getGraduationCollege());

            // IMPORTANT
            old.setResumeLink(profile.getResumeLink());

            return repository.save(old);

        } else {

            return repository.save(profile);
        }
    }

    // ================= GET BY USER ID =================
    public Optional<StudentProfile> getByUserId(Long userId) {

        return repository.findByUserId(userId);
    }

    // ================= GET ALL =================
    public List<StudentProfile> getAllProfiles() {

        return repository.findAll();
    }

    // ================= GET BY ID =================
    public StudentProfile getProfileById(Long id) {

        return repository.findById(id).orElse(null);
    }

    // ================= DELETE =================
    public void deleteProfile(Long id) {

        repository.deleteById(id);
    }
}