package com.example.taskmanagement.repositories;

import com.example.taskmanagement.entity.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// User: Entity mà Repository này quản lý
// Long: Kiểu dữ liệu của ID (private Long id trong User.java)
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}