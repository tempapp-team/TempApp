
package com.tempapp.controller;

import com.tempapp.dto.TaskCreateRequest;
import com.tempapp.dto.TaskResponse;
import com.tempapp.dto.TaskUpdateRequest;
import com.tempapp.entity.User;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.TaskService;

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
    public List<TaskResponse> getAllTasks(Authentication authentication) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.getAllTasks(userId);
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTask(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskService.getTask(userId, taskId);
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
