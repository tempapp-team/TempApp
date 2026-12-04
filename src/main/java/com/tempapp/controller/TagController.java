package com.tempapp.controller;

import com.tempapp.dto.TagCreateRequest;
import com.tempapp.dto.TagResponse;
import com.tempapp.dto.TagUpdateRequest;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.TagService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagService tagService;
    private final UserRepository userRepository;

    public TagController(
            TagService tagService,
            UserRepository userRepository
    ) {
        this.tagService = tagService;
        this.userRepository = userRepository;
    }

    // Создание тега
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse createTag(
            @Valid @RequestBody TagCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return tagService.createTag(userId, request);
    }

    // Получение всех тегов пользователя
    @GetMapping
    public List<TagResponse> getTags(Authentication authentication) {

        UUID userId = getCurrentUserId(authentication);

        return tagService.getTags(userId);
    }

    // Получение тега по ID
    @GetMapping("/{tagId}")
    public TagResponse getTag(
            @PathVariable UUID tagId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return tagService.getTag(userId, tagId);
    }

    // Обновление тега
    @PutMapping("/{tagId}")
    public TagResponse updateTag(
            @PathVariable UUID tagId,
            @Valid @RequestBody TagUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return tagService.updateTag(userId, tagId, request);
    }

    // Удаление тега
    @DeleteMapping("/{tagId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(
            @PathVariable UUID tagId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        tagService.deleteTag(userId, tagId);
    }

    // Получение UUID текущего пользователя
    private UUID getCurrentUserId(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}