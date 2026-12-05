
package com.tempapp.service;

import com.tempapp.dto.EventCreateRequest;
import com.tempapp.dto.EventResponse;
import com.tempapp.dto.EventUpdateRequest;
import com.tempapp.entity.Event;
import com.tempapp.entity.User;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.EventRepository;
import com.tempapp.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public EventService(
            EventRepository eventRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public EventResponse createEvent(
            UUID userId,
            EventCreateRequest request
    ) {
        validateDates(request.getStartAt(), request.getEndAt());

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                );

        Event event = new Event();
        event.setUser(user);
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setColor(request.getColor());
        event.setStartAt(request.getStartAt());
        event.setEndAt(request.getEndAt());
        event.setRecurrenceRule(request.getRecurrenceRule());

        Event savedEvent = eventRepository.save(event);

        notificationService.createEventNotification(savedEvent);

        return mapToResponse(savedEvent);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEvents(UUID userId) {
        return eventRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getEvent(UUID userId, UUID eventId) {
        Event event = findEvent(userId, eventId);
        return mapToResponse(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsBetween(
            UUID userId,
            OffsetDateTime start,
            OffsetDateTime end
    ) {
        validateDates(start, end);

        return eventRepository
                .findAllByUserIdAndStartAtBetweenOrderByStartAtAsc(
                        userId,
                        start,
                        end
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Transactional
    public EventResponse updateEvent(
            UUID userId,
            UUID eventId,
            EventUpdateRequest request
    ) {
        validateDates(request.getStartAt(), request.getEndAt());

        Event event = findEvent(userId, eventId);

        OffsetDateTime oldStartAt = event.getStartAt();
        OffsetDateTime oldEndAt = event.getEndAt();

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setColor(request.getColor());
        event.setStartAt(request.getStartAt());
        event.setEndAt(request.getEndAt());
        event.setRecurrenceRule(request.getRecurrenceRule());

        Event updatedEvent = eventRepository.save(event);

        boolean scheduleChanged =
                !oldStartAt.equals(updatedEvent.getStartAt())
                        || !oldEndAt.equals(updatedEvent.getEndAt());

        if (scheduleChanged) {
            notificationService.createEventRescheduledNotification(
                    updatedEvent
            );
        }

        return mapToResponse(updatedEvent);
    }


    @Transactional
    public void deleteEvent(UUID userId, UUID eventId) {
        Event event = findEvent(userId, eventId);
        eventRepository.delete(event);
    }

    private Event findEvent(UUID userId, UUID eventId) {
        return eventRepository.findByIdAndUserId(eventId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Событие не найдено")
                );
    }

    private void validateDates(
            OffsetDateTime startAt,
            OffsetDateTime endAt
    ) {
        if (startAt == null || endAt == null) {
            throw new IllegalArgumentException(
                    "Дата начала и окончания обязательны"
            );
        }

        if (!endAt.isAfter(startAt)) {
            throw new IllegalArgumentException(
                    "Дата окончания должна быть позже даты начала"
            );
        }
    }

    private EventResponse mapToResponse(Event event) {
        EventResponse response = new EventResponse();

        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setLocation(event.getLocation());
        response.setColor(event.getColor());
        response.setStartAt(event.getStartAt());
        response.setEndAt(event.getEndAt());
        response.setRecurrenceRule(event.getRecurrenceRule());
        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        return response;
    }
}
