
package com.tempapp.controller;

import com.tempapp.dto.TaskCreateRequest;
import com.tempapp.dto.TaskResponse;
import com.tempapp.dto.TaskUpdateRequest;
import com.tempapp.entity.User;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.TaskService;
import com.tempapp.enums.TaskPriority;
import com.tempapp.enums.TaskStatus;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(
            TaskService taskService,
            UserRepository userRepository
    ) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    private UUID getCurrentUserId(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Авторизованный пользователь не найден")
                );

        return user.getId();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @Valid @RequestBody TaskCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.createTask(userId, request);
    }


    @GetMapping
    public List<TaskResponse> getAllTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String direction,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.getFilteredTasks(
                userId,
                status,
                priority,
                sortBy,
                direction
        );
    }


    @GetMapping("/{taskId}")
    public TaskResponse getTask(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.getTask(userId, taskId);
    }

    @GetMapping("/{taskId}/subtasks")
    public List<TaskResponse> getSubtasks(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.getSubtasks(userId, taskId);
    }

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
            @PathVariable UUID taskId,
            @Valid @RequestBody TaskUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.updateTask(userId, taskId, request);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        taskService.deleteTask(userId, taskId);
    }
}
