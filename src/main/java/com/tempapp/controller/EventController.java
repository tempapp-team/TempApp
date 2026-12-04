
package com.tempapp.controller;

import com.tempapp.dto.EventCreateRequest;
import com.tempapp.dto.EventResponse;
import com.tempapp.dto.EventUpdateRequest;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.UserRepository;
import com.tempapp.service.EventService;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final UserRepository userRepository;

    public EventController(
            EventService eventService,
            UserRepository userRepository
    ) {
        this.eventService = eventService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @Valid @RequestBody EventCreateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        return eventService.createEvent(userId, request);
    }

    @GetMapping
    public List<EventResponse> getEvents(
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        return eventService.getEvents(userId);
    }

    @GetMapping("/{eventId}")
    public EventResponse getEvent(
            @PathVariable UUID eventId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        return eventService.getEvent(userId, eventId);
    }

    @GetMapping("/between")
    public List<EventResponse> getEventsBetween(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime end,

            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        return eventService.getEventsBetween(userId, start, end);
    }

    @PutMapping("/{eventId}")
    public EventResponse updateEvent(
            @PathVariable UUID eventId,
            @Valid @RequestBody EventUpdateRequest request,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        return eventService.updateEvent(userId, eventId, request);
    }

    @DeleteMapping("/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(
            @PathVariable UUID eventId,
            Authentication authentication
    ) {
        UUID userId = getCurrentUserId(authentication);
        eventService.deleteEvent(userId, eventId);
    }

    private UUID getCurrentUserId(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                )
                .getId();
    }
}
