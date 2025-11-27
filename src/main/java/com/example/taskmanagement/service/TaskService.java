package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.PaginatedResponse;
import com.example.taskmanagement.dto.TaskFilterRequest;
import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.dto.TaskResponse;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.entity.User;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UnauthorizedException;
import com.example.taskmanagement.repositories.TaskRepository;
import com.example.taskmanagement.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Lấy user hiện tại từ SecurityContext
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found: {}", username);
                    return new ResourceNotFoundException("User not found");
                });
    }

    // Kiểm tra user có role ADMIN không
    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
    }

    // Get all tasks (chỉ admin)
    public List<TaskResponse> getAllTasks() {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to view all tasks");
            throw new UnauthorizedException("Only admin can view all tasks");
        }
        logger.info("Admin retrieving all tasks");
        List<Task> tasks = taskRepository.findAll();
        return tasks.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get all tasks của user hiện tại
    public List<TaskResponse> getAllUserTasks() {
        User user = getCurrentUser();
        logger.info("Retrieving all tasks for user: {}", user.getUsername());
        List<Task> tasks = taskRepository.findByUser(user);
        logger.info("Found {} tasks for user: {}", tasks.size(), user.getUsername());
        return tasks.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get task by ID (chỉ xem được nếu là chủ sở hữu hoặc admin)
    public TaskResponse getTaskById(Long taskId) {
        logger.info("Retrieving task ID: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> {
                    logger.error("Task not found: {}", taskId);
                    return new ResourceNotFoundException("Task not found");
                });
        
        User currentUser = getCurrentUser();
        
        // Admin có thể xem tất cả task
        if (isAdmin()) {
            logger.info("Admin accessed task ID: {}", taskId);
            return convertToResponse(task);
        }
        
        // User bình thường chỉ xem được task của mình
        if (!task.getUser().getId().equals(currentUser.getId())) {
            logger.warn("User {} attempted to access task {} they don't own", currentUser.getUsername(), taskId);
            throw new UnauthorizedException("You don't have permission to view this task");
        }
        
        logger.info("User {} accessed their task ID: {}", currentUser.getUsername(), taskId);
        return convertToResponse(task);
    }

    // Create new task
    public TaskResponse createTask(TaskRequest request) {
        User user = getCurrentUser();
        logger.info("User {} creating task with title: {}", user.getUsername(), request.getTitle());
        
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        task.setUser(user);
        task.setCreatedAt(LocalDateTime.now());
        
        Task savedTask = taskRepository.save(task);
        logger.info("Task created successfully with ID: {} for user: {}", savedTask.getId(), user.getUsername());
        return convertToResponse(savedTask);
    }

    // Update task (chỉ update được nếu là chủ sở hữu)
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        logger.info("Updating task ID: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> {
                    logger.error("Task not found for update: {}", taskId);
                    return new ResourceNotFoundException("Task not found");
                });
        
        User currentUser = getCurrentUser();
        if (!task.getUser().getId().equals(currentUser.getId()) && !isAdmin()) {
            logger.warn("User {} attempted to update task {} they don't own", currentUser.getUsername(), taskId);
            throw new UnauthorizedException("You don't have permission to update this task");
        }
        
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());
        
        Task updatedTask = taskRepository.save(task);
        logger.info("Task updated successfully: {}", taskId);
        return convertToResponse(updatedTask);
    }

    // Delete task (chỉ delete được nếu là chủ sở hữu)
    public void deleteTask(Long taskId) {
        logger.info("Deleting task ID: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> {
                    logger.error("Task not found for delete: {}", taskId);
                    return new ResourceNotFoundException("Task not found");
                });
        
        User currentUser = getCurrentUser();
        if (!task.getUser().getId().equals(currentUser.getId()) && !isAdmin()) {
            logger.warn("User {} attempted to delete task {} they don't own", currentUser.getUsername(), taskId);
            throw new UnauthorizedException("You don't have permission to delete this task");
        }
        
        taskRepository.delete(task);
        logger.info("Task deleted successfully: {}", taskId);
    }

    // Mark task as completed
    public TaskResponse completeTask(Long taskId) {
        logger.info("Completing task ID: {}", taskId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> {
                    logger.error("Task not found for complete: {}", taskId);
                    return new ResourceNotFoundException("Task not found");
                });
        
        User currentUser = getCurrentUser();
        if (!task.getUser().getId().equals(currentUser.getId()) && !isAdmin()) {
            logger.warn("User {} attempted to complete task {} they don't own", currentUser.getUsername(), taskId);
            throw new UnauthorizedException("You don't have permission to complete this task");
        }
        
        task.setCompleted(true);
        Task updatedTask = taskRepository.save(task);
        logger.info("Task marked as completed: {}", taskId);
        return convertToResponse(updatedTask);
    }

    // Get user tasks with filter and pagination
    public PaginatedResponse<TaskResponse> getUserTasksWithFilter(TaskFilterRequest filterRequest) {
        User user = getCurrentUser();
        logger.info("Retrieving tasks for user: {} with filter: status={}, sortBy={}, sortDirection={}, page={}, pageSize={}",
                user.getUsername(), filterRequest.getStatus(), filterRequest.getSortBy(), 
                filterRequest.getSortDirection(), filterRequest.getPage(), filterRequest.getPageSize());
        
        Sort sort = createSort(filterRequest.getSortBy(), filterRequest.getSortDirection());
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize(), sort);
        
        Page<Task> tasksPage;
        if (filterRequest.getStatus() != null && !filterRequest.getStatus().isEmpty()) {
            boolean isCompleted = "COMPLETED".equalsIgnoreCase(filterRequest.getStatus());
            tasksPage = taskRepository.findByUserAndCompleted(user, isCompleted, pageable);
            logger.info("Filtered tasks by status: {}", filterRequest.getStatus());
        } else {
            tasksPage = taskRepository.findByUser(user, pageable);
        }
        
        List<TaskResponse> content = tasksPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        logger.info("Retrieved {} tasks (total: {}) for user: {}", 
                content.size(), tasksPage.getTotalElements(), user.getUsername());
        
        return new PaginatedResponse<>(
                content,
                tasksPage.getTotalElements(),
                tasksPage.getTotalPages(),
                tasksPage.getNumber(),
                tasksPage.getSize()
        );
    }

    // Get all tasks with filter and pagination (admin only)
    public PaginatedResponse<TaskResponse> getAllTasksWithFilter(TaskFilterRequest filterRequest) {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to view all tasks with filter");
            throw new UnauthorizedException("Only admin can view all tasks");
        }
        
        logger.info("Admin retrieving all tasks with filter: status={}, sortBy={}, sortDirection={}, page={}, pageSize={}",
                filterRequest.getStatus(), filterRequest.getSortBy(), 
                filterRequest.getSortDirection(), filterRequest.getPage(), filterRequest.getPageSize());
        
        Sort sort = createSort(filterRequest.getSortBy(), filterRequest.getSortDirection());
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize(), sort);
        
        Page<Task> tasksPage;
        if (filterRequest.getStatus() != null && !filterRequest.getStatus().isEmpty()) {
            boolean isCompleted = "COMPLETED".equalsIgnoreCase(filterRequest.getStatus());
            tasksPage = taskRepository.findByCompleted(isCompleted, pageable);
            logger.info("Admin filtered tasks by status: {}", filterRequest.getStatus());
        } else {
            tasksPage = taskRepository.findAll(pageable);
        }
        
        List<TaskResponse> content = tasksPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        logger.info("Admin retrieved {} tasks (total: {})", content.size(), tasksPage.getTotalElements());
        
        return new PaginatedResponse<>(
                content,
                tasksPage.getTotalElements(),
                tasksPage.getTotalPages(),
                tasksPage.getNumber(),
                tasksPage.getSize()
        );
    }

    // Get all tasks with pagination (admin only) - without filter
    public PaginatedResponse<TaskResponse> getAllTasksWithPaginationAdmin(int page, int pageSize, String sortBy, String sortDirection) {
        if (!isAdmin()) {
            logger.warn("Non-admin user attempted to view all tasks with pagination");
            throw new UnauthorizedException("Only admin can view all tasks");
        }
        
        logger.info("Admin retrieving all tasks with pagination: sortBy={}, sortDirection={}, page={}, pageSize={}",
                sortBy, sortDirection, page, pageSize);
        
        Sort sort = createSort(sortBy, sortDirection);
        Pageable pageable = PageRequest.of(page, pageSize, sort);
        
        Page<Task> tasksPage = taskRepository.findAll(pageable);
        
        List<TaskResponse> content = tasksPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        logger.info("Admin retrieved {} tasks (total: {})", content.size(), tasksPage.getTotalElements());
        
        return new PaginatedResponse<>(
                content,
                tasksPage.getTotalElements(),
                tasksPage.getTotalPages(),
                tasksPage.getNumber(),
                tasksPage.getSize()
        );
    }

    // Helper method to create Sort object based on sortBy and sortDirection
    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        if ("DUE_DATE".equalsIgnoreCase(sortBy)) {
            return Sort.by(direction, "dueDate");
        } else {
            // Default to CREATED_DATE
            return Sort.by(direction, "createdAt");
        }
    }

    // Convert Task entity to TaskResponse DTO
    private TaskResponse convertToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUser().getUsername()
        );
    }
}
