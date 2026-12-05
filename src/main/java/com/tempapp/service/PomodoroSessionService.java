
package com.tempapp.service;

import com.tempapp.dto.PomodoroSessionCreateRequest;
import com.tempapp.dto.PomodoroSessionResponse;
import com.tempapp.dto.PomodoroSessionUpdateRequest;
import com.tempapp.entity.PomodoroSession;
import com.tempapp.entity.Task;
import com.tempapp.entity.User;
import com.tempapp.enums.PomodoroStatus;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.PomodoroSessionRepository;
import com.tempapp.repository.TaskRepository;
import com.tempapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PomodoroSessionService {

    private final PomodoroSessionRepository pomodoroSessionRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public PomodoroSessionService(
            PomodoroSessionRepository pomodoroSessionRepository,
            TaskRepository taskRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.pomodoroSessionRepository = pomodoroSessionRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PomodoroSessionResponse createSession(
            UUID userId,
            PomodoroSessionCreateRequest request
    ) {
        if (pomodoroSessionRepository.existsByUserIdAndStatus(
                userId, PomodoroStatus.RUNNING
        ) || pomodoroSessionRepository.existsByUserIdAndStatus(
                userId, PomodoroStatus.PAUSED
        )) {
            throw new IllegalArgumentException(
                    "У пользователя уже есть активная Pomodoro-сессия"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                );

        Task task = null;

        if (request.getTaskId() != null) {
            task = taskRepository.findByIdAndUserId(
                    request.getTaskId(), userId
            ).orElseThrow(() ->
                    new ResourceNotFoundException("Задача не найдена")
            );
        }

        PomodoroSession session = new PomodoroSession();
        session.setUser(user);
        session.setTask(task);
        session.setStatus(PomodoroStatus.RUNNING);
        session.setStartedAt(OffsetDateTime.now());
        session.setPlannedWorkSeconds(request.getPlannedWorkSeconds());
        session.setPlannedBreakSeconds(request.getPlannedBreakSeconds());
        session.setSavePartialResult(request.isSavePartialResult());

        PomodoroSession savedSession =
                pomodoroSessionRepository.save(session);

        notificationService.createRestReminder(savedSession);

        return mapToResponse(savedSession);
    }

    @Transactional(readOnly = true)
    public List<PomodoroSessionResponse> getSessions(UUID userId) {
        return pomodoroSessionRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PomodoroSessionResponse getSession(UUID userId, UUID sessionId) {
        return mapToResponse(findSession(userId, sessionId));
    }

    @Transactional
    public PomodoroSessionResponse updateSession(
            UUID userId,
            UUID sessionId,
            PomodoroSessionUpdateRequest request
    ) {
        PomodoroSession session = findSession(userId, sessionId);

        if (session.getStatus() == PomodoroStatus.COMPLETED
                || session.getStatus() == PomodoroStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Нельзя изменить завершённую или отменённую сессию"
            );
        }

        if (request.getActualWorkSeconds() != null) {
            session.setActualWorkSeconds(request.getActualWorkSeconds());
        }

        if (request.getActualBreakSeconds() != null) {
            session.setActualBreakSeconds(request.getActualBreakSeconds());
        }

        if (request.getSavePartialResult() != null) {
            session.setSavePartialResult(request.getSavePartialResult());
        }

        return mapToResponse(pomodoroSessionRepository.save(session));
    }

    @Transactional
    public PomodoroSessionResponse pauseSession(UUID userId, UUID sessionId) {
        PomodoroSession session = findSession(userId, sessionId);

        if (session.getStatus() != PomodoroStatus.RUNNING) {
            throw new IllegalArgumentException(
                    "На паузу можно поставить только работающую сессию"
            );
        }

        session.setStatus(PomodoroStatus.PAUSED);
        session.setPausedAt(OffsetDateTime.now());
        notificationService.cancelRestReminder(session);

        return mapToResponse(pomodoroSessionRepository.save(session));
    }

    @Transactional
    public PomodoroSessionResponse resumeSession(UUID userId, UUID sessionId) {
        PomodoroSession session = findSession(userId, sessionId);

        if (session.getStatus() != PomodoroStatus.PAUSED) {
            throw new IllegalArgumentException(
                    "Возобновить можно только сессию на паузе"
            );
        }

        session.setStatus(PomodoroStatus.RUNNING);
        session.setPausedAt(null);
        session.setStartedAt(OffsetDateTime.now());

        PomodoroSession savedSession =
                pomodoroSessionRepository.save(session);

        notificationService.createRestReminder(savedSession);

        return mapToResponse(savedSession);
    }

    @Transactional
    public PomodoroSessionResponse completeSession(
            UUID userId,
            UUID sessionId
    ) {
        PomodoroSession session = findSession(userId, sessionId);

        if (session.getStatus() != PomodoroStatus.RUNNING
                && session.getStatus() != PomodoroStatus.PAUSED) {
            throw new IllegalArgumentException(
                    "Эту сессию нельзя завершить"
            );
        }

        session.setStatus(PomodoroStatus.COMPLETED);
        session.setEndedAt(OffsetDateTime.now());
        session.setPausedAt(null);
        notificationService.cancelRestReminder(session);

        return mapToResponse(pomodoroSessionRepository.save(session));
    }

    @Transactional
    public PomodoroSessionResponse cancelSession(UUID userId, UUID sessionId) {
        PomodoroSession session = findSession(userId, sessionId);

        if (session.getStatus() == PomodoroStatus.COMPLETED
                || session.getStatus() == PomodoroStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Эту сессию нельзя отменить"
            );
        }

        session.setStatus(PomodoroStatus.CANCELLED);
        session.setEndedAt(OffsetDateTime.now());
        session.setPausedAt(null);
        notificationService.cancelRestReminder(session);

        return mapToResponse(pomodoroSessionRepository.save(session));
    }

    private PomodoroSession findSession(UUID userId, UUID sessionId) {
        return pomodoroSessionRepository.findByIdAndUserId(
                sessionId, userId
        ).orElseThrow(() ->
                new ResourceNotFoundException("Pomodoro-сессия не найдена")
        );
    }

    private PomodoroSessionResponse mapToResponse(PomodoroSession session) {
        PomodoroSessionResponse response = new PomodoroSessionResponse();

        response.setId(session.getId());
        response.setTaskId(
                session.getTask() != null ? session.getTask().getId() : null
        );
        response.setStatus(session.getStatus());
        response.setStartedAt(session.getStartedAt());
        response.setPausedAt(session.getPausedAt());
        response.setEndedAt(session.getEndedAt());
        response.setPlannedWorkSeconds(session.getPlannedWorkSeconds());
        response.setPlannedBreakSeconds(session.getPlannedBreakSeconds());
        response.setActualWorkSeconds(session.getActualWorkSeconds());
        response.setActualBreakSeconds(session.getActualBreakSeconds());
        response.setSavePartialResult(session.isSavePartialResult());
        response.setCreatedAt(session.getCreatedAt());

        return response;
    }
}
