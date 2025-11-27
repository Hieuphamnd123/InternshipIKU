package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.ApiResponse;
import com.example.taskmanagement.dto.PaginatedResponse;
import com.example.taskmanagement.dto.TaskFilterRequest;
import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.dto.TaskResponse;
import com.example.taskmanagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Task Management", description = "APIs for managing tasks")
@SecurityRequirement(name = "Bearer Authentication")
public class TaskController {
    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Get all tasks of current user with pagination, filter and sort
    @PostMapping("/search")
    @Operation(summary = "Get user tasks with pagination and filter", 
               description = "Retrieve user tasks with pagination, filter by status (PENDING/COMPLETED), and sort")
    public ResponseEntity<ApiResponse<PaginatedResponse<TaskResponse>>> getUserTasksWithFilter(
            @Valid @RequestBody TaskFilterRequest filterRequest) {
        logger.info("Request: Get user tasks with filter - status={}, sortBy={}, sortDirection={}, page={}, pageSize={}",
                filterRequest.getStatus(), filterRequest.getSortBy(), filterRequest.getSortDirection(),
                filterRequest.getPage(), filterRequest.getPageSize());
        
        PaginatedResponse<TaskResponse> tasks = taskService.getUserTasksWithFilter(filterRequest);
        logger.info("Retrieved {} tasks (total: {}) for user", 
                tasks.getContent().size(), tasks.getTotalElements());
        
        return ResponseEntity.ok(new ApiResponse<>("Tasks retrieved successfully", true, tasks));
    }

    // Get all tasks (admin only) with pagination, filter and sort
    @PostMapping("/admin/search")
    @Operation(summary = "Get all tasks with pagination and filter (Admin only)", 
               description = "Retrieve all tasks with pagination, filter by status (PENDING/COMPLETED), and sort (admin only)")
    public ResponseEntity<ApiResponse<PaginatedResponse<TaskResponse>>> getAllTasksWithFilter(
            @Valid @RequestBody TaskFilterRequest filterRequest) {
        logger.info("Admin request: Get all tasks with filter - status={}, sortBy={}, sortDirection={}, page={}, pageSize={}",
                filterRequest.getStatus(), filterRequest.getSortBy(), filterRequest.getSortDirection(),
                filterRequest.getPage(), filterRequest.getPageSize());
        
        PaginatedResponse<TaskResponse> tasks = taskService.getAllTasksWithFilter(filterRequest);
        logger.info("Admin retrieved {} tasks (total: {})", 
                tasks.getContent().size(), tasks.getTotalElements());
        
        return ResponseEntity.ok(new ApiResponse<>("Tasks retrieved successfully", true, tasks));
    }

    // Get all tasks (admin only) with pagination
    @GetMapping("/admin/all")
    @Operation(summary = "Get all tasks with pagination (Admin only)", description = "Retrieve all tasks with pagination, sort (admin only)")
    public ResponseEntity<ApiResponse<PaginatedResponse<TaskResponse>>> getAllTasksAdmin(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "Sort by: CREATED_DATE or DUE_DATE") @RequestParam(defaultValue = "CREATED_DATE") String sortBy,
            @Parameter(description = "Sort direction: ASC or DESC") @RequestParam(defaultValue = "DESC") String sortDirection) {
        logger.info("Admin request: Get all tasks with pagination - page={}, pageSize={}, sortBy={}, sortDirection={}",
                page, pageSize, sortBy, sortDirection);
        PaginatedResponse<TaskResponse> tasks = taskService.getAllTasksWithPaginationAdmin(page, pageSize, sortBy, sortDirection);
        logger.info("Retrieved {} tasks (total: {}) for admin", tasks.getContent().size(), tasks.getTotalElements());
        return ResponseEntity.ok(new ApiResponse<>("All tasks retrieved successfully", true, tasks));
    }

    // Get all tasks of current user
    @GetMapping
    @Operation(summary = "Get all tasks of current user", description = "Retrieve all tasks of the current user")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAllTasks() {
        logger.info("Request: Get all tasks of current user");
        List<TaskResponse> tasks = taskService.getAllUserTasks();
        logger.info("Retrieved {} tasks for user", tasks.size());
        return ResponseEntity.ok(new ApiResponse<>("Tasks retrieved successfully", true, tasks));
    }

    // Get task by ID
    @GetMapping("/{taskId}")
    @Operation(summary = "Get task by ID", description = "Retrieve a specific task by ID (owner or admin only)")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(@PathVariable Long taskId) {
        logger.info("Request: Get task by ID: {}", taskId);
        TaskResponse task = taskService.getTaskById(taskId);
        logger.info("Task retrieved successfully: {}", taskId);
        return ResponseEntity.ok(new ApiResponse<>("Task retrieved successfully", true, task));
    }

    // Create new task
    @PostMapping
    @Operation(summary = "Create task", description = "Create a new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(@Valid @RequestBody TaskRequest request) {
        logger.info("Request: Create task with title: {}", request.getTitle());
        TaskResponse task = taskService.createTask(request);
        logger.info("Task created successfully with ID: {}", task.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Task created successfully", true, task));
    }

    // Update task
    @PutMapping("/{taskId}")
    @Operation(summary = "Update task", description = "Update a task (only if owner)")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(@PathVariable Long taskId, @Valid @RequestBody TaskRequest request) {
        logger.info("Request: Update task ID: {}", taskId);
        TaskResponse task = taskService.updateTask(taskId, request);
        logger.info("Task updated successfully: {}", taskId);
        return ResponseEntity.ok(new ApiResponse<>("Task updated successfully", true, task));
    }

    // Delete task
    @DeleteMapping("/{taskId}")
    @Operation(summary = "Delete task", description = "Delete a task (only if owner)")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long taskId) {
        logger.info("Request: Delete task ID: {}", taskId);
        taskService.deleteTask(taskId);
        logger.info("Task deleted successfully: {}", taskId);
        return ResponseEntity.ok(new ApiResponse<>("Task deleted successfully", true));
    }

    // Mark task as completed
    @PatchMapping("/{taskId}/complete")
    @Operation(summary = "Complete task", description = "Mark a task as completed (only if owner)")
    public ResponseEntity<ApiResponse<TaskResponse>> completeTask(@PathVariable Long taskId) {
        logger.info("Request: Complete task ID: {}", taskId);
        TaskResponse task = taskService.completeTask(taskId);
        logger.info("Task marked as completed: {}", taskId);
        return ResponseEntity.ok(new ApiResponse<>("Task marked as completed", true, task));
    }
}
