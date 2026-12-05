
package com.tempapp.controller;

import com.tempapp.dto.PomodoroSessionCreateRequest;
import com.tempapp.dto.PomodoroSessionResponse;
import com.tempapp.dto.PomodoroSessionUpdateRequest;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.PomodoroSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pomodoro-sessions")
public class PomodoroSessionController {

    private final PomodoroSessionService pomodoroSessionService;
    private final UserRepository userRepository;

    public PomodoroSessionController(
            PomodoroSessionService pomodoroSessionService,
            UserRepository userRepository
    ) {
        this.pomodoroSessionService = pomodoroSessionService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PomodoroSessionResponse createSession(
            @Valid @RequestBody PomodoroSessionCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.createSession(userId, request);
    }

    @GetMapping
    public List<PomodoroSessionResponse> getSessions(
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.getSessions(userId);
    }

    @GetMapping("/{sessionId}")
    public PomodoroSessionResponse getSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.getSession(userId, sessionId);
    }

    @PutMapping("/{sessionId}")
    public PomodoroSessionResponse updateSession(
            @PathVariable UUID sessionId,
            @Valid @RequestBody PomodoroSessionUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.updateSession(
                userId, sessionId, request
        );
    }

    @PostMapping("/{sessionId}/pause")
    public PomodoroSessionResponse pauseSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.pauseSession(userId, sessionId);
    }

    @PostMapping("/{sessionId}/resume")
    public PomodoroSessionResponse resumeSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.resumeSession(userId, sessionId);
    }

    @PostMapping("/{sessionId}/complete")
    public PomodoroSessionResponse completeSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.completeSession(userId, sessionId);
    }

    @PostMapping("/{sessionId}/cancel")
    public PomodoroSessionResponse cancelSession(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);

        return pomodoroSessionService.cancelSession(userId, sessionId);
    }

    private UUID getCurrentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}
