
package com.tempapp.controller;

import com.tempapp.dto.ChecklistItemCreateRequest;
import com.tempapp.dto.ChecklistItemResponse;
import com.tempapp.dto.ChecklistItemUpdateRequest;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.ChecklistItemService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/checklists/{checklistId}/items")
public class ChecklistItemController {

    private final ChecklistItemService checklistItemService;
    private final UserRepository userRepository;

    public ChecklistItemController(
            ChecklistItemService checklistItemService,
            UserRepository userRepository
    ) {
        this.checklistItemService = checklistItemService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistItemResponse createItem(
            @PathVariable UUID checklistId,
            @Valid @RequestBody ChecklistItemCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistItemService.createItem(
                userId,
                checklistId,
                request
        );
    }

    @GetMapping
    public List<ChecklistItemResponse> getItems(
            @PathVariable UUID checklistId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistItemService.getItems(userId, checklistId);
    }

    @PutMapping("/{itemId}")
    public ChecklistItemResponse updateItem(
            @PathVariable UUID checklistId,
            @PathVariable UUID itemId,
            @Valid @RequestBody ChecklistItemUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return checklistItemService.updateItem(
                userId,
                checklistId,
                itemId,
                request
        );
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable UUID checklistId,
            @PathVariable UUID itemId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        checklistItemService.deleteItem(
                userId,
                checklistId,
                itemId
        );
    }

    private UUID getCurrentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}
