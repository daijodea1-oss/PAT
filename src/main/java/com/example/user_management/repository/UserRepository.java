package com.example.user_management.repository;

import com.example.user_management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByRole(String role);

    User findByEmail(String email);

    User findByEmailIgnoreCase(String email);
}