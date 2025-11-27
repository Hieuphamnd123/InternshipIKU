package com.example.taskmanagement.repositories;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUser(User user);
    
    // Get all tasks of user with pagination and filtering
    Page<Task> findByUser(User user, Pageable pageable);
    
    // Get completed tasks of user
    Page<Task> findByUserAndCompleted(User user, boolean completed, Pageable pageable);
    
    // Get all tasks with pagination and filtering (admin only)
    Page<Task> findAll(Pageable pageable);
    
    // Get completed/pending tasks (admin only)
    Page<Task> findByCompleted(boolean completed, Pageable pageable);
    
    // Custom query for user tasks with status filter
    @Query("SELECT t FROM Task t WHERE t.user = :user AND (:status IS NULL OR t.completed = :status) ORDER BY t.createdAt DESC")
    List<Task> findUserTasksWithStatusFilter(@Param("user") User user, @Param("status") Boolean status);
}