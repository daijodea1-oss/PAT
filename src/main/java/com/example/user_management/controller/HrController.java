package com.example.user_management.controller;

import com.example.user_management.model.StudentProfile;
import com.example.user_management.repository.StudentProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hr")
@CrossOrigin("*")
public class HrController {

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    // ================= GET ALL STUDENT PROFILES =================
    @GetMapping("/students")
    public ResponseEntity<List<StudentProfile>> getAllStudents() {

        try {
            List<StudentProfile> students =
                    studentProfileRepository.findAll();

            if (students == null) {
                return ResponseEntity.ok(List.of());
            }

            System.out.println("TOTAL STUDENTS FOUND = " + students.size());

            return ResponseEntity.ok(students);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(List.of());
        }
    }
}