package com.example.taskmanagement.repositories;

import com.example.taskmanagement.entity.Role;
import com.example.taskmanagement.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    // Phương thức tìm kiếm role theo tên (Enum)
    Optional<Role> findByName(RoleName name);
}