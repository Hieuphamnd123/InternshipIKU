package com.example.taskmanagement.config;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.RoleName;
import com.example.taskmanagement.repositories.RoleRepository; // <--- Đã sửa: repository (số ít)
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    // CommandLineRunner là cách chuẩn để chạy code khi ứng dụng khởi động
    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            System.out.println("Initializing default roles...");
            // Kiểm tra và tạo ROLE_USER
            if (roleRepository.findByName(RoleName.ROLE_USER).isEmpty()) {
                roleRepository.save(new Role(RoleName.ROLE_USER));
            }
            // Kiểm tra và tạo ROLE_ADMIN
            if (roleRepository.findByName(RoleName.ROLE_ADMIN).isEmpty()) {
                roleRepository.save(new Role(RoleName.ROLE_ADMIN));
            }
            System.out.println("Roles initialized successfully.");
        };
    }
}