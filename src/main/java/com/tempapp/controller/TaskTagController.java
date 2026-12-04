
package com.tempapp.controller;

import com.tempapp.dto.TagResponse;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.TaskTagService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks/{taskId}/tags")
public class TaskTagController {

    private final TaskTagService taskTagService;
    private final UserRepository userRepository;

    public TaskTagController(
            TaskTagService taskTagService,
            UserRepository userRepository
    ) {
        this.taskTagService = taskTagService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{tagId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void addTagToTask(
            @PathVariable UUID taskId,
            @PathVariable UUID tagId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        taskTagService.addTagToTask(userId, taskId, tagId);
    }

    @GetMapping
    public List<TagResponse> getTaskTags(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return taskTagService.getTaskTags(userId, taskId);
    }

    @DeleteMapping("/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTagFromTask(
            @PathVariable UUID taskId,
            @PathVariable UUID tagId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        taskTagService.removeTagFromTask(userId, taskId, tagId);
    }

    private UUID getCurrentUserId(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}
