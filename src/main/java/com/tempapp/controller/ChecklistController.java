package com.tempapp.controller;

import com.tempapp.dto.ChecklistCreateRequest;
import com.tempapp.dto.ChecklistResponse;
import com.tempapp.dto.ChecklistUpdateRequest;
import com.tempapp.service.ChecklistService;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ChecklistController {

    private final ChecklistService checklistService;
    private final UserRepository userRepository;

    public ChecklistController(
            ChecklistService checklistService,
            UserRepository userRepository
    ) {
        this.checklistService = checklistService;
        this.userRepository = userRepository;
    }

    // Создание чек-листа для задачи
    @PostMapping("/tasks/{taskId}/checklists")
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistResponse createChecklist(
            @PathVariable UUID taskId,
            @Valid @RequestBody ChecklistCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistService.createChecklist(userId, taskId, request);
    }

    // Получение всех чек-листов задачи
    @GetMapping("/tasks/{taskId}/checklists")
    public List<ChecklistResponse> getChecklists(
            @PathVariable UUID taskId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistService.getChecklists(userId, taskId);
    }

    // Изменение чек-листа
    @PutMapping("/checklists/{checklistId}")
    public ChecklistResponse updateChecklist(
            @PathVariable UUID checklistId,
            @Valid @RequestBody ChecklistUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistService.updateChecklist(userId, checklistId, request);
    }

    // Удаление чек-листа
    @DeleteMapping("/checklists/{checklistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteChecklist(
            @PathVariable UUID checklistId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        checklistService.deleteChecklist(userId, checklistId);
    }

    // Получение ID текущего пользователя
    private UUID getCurrentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}