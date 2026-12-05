
package com.tempapp.service;

import com.tempapp.entity.Notification;
import com.tempapp.entity.NotificationSettings;
import com.tempapp.entity.Event;
import com.tempapp.entity.Task;
import com.tempapp.entity.PomodoroSession;
import com.tempapp.enums.NotificationChannel;
import com.tempapp.enums.NotificationStatus;
import com.tempapp.repository.NotificationRepository;
import com.tempapp.repository.NotificationSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationSettingsRepository notificationSettingsRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            NotificationSettingsRepository notificationSettingsRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.notificationSettingsRepository = notificationSettingsRepository;
    }

    @Transactional
    public void createNewTaskNotification(Task task) {
        NotificationSettings settings = getSettings(task);

        if (settings != null && !settings.isNotifyNewTasks()) {
            return;
        }

        createNotification(task, "NEW_TASK", OffsetDateTime.now());
    }

    @Transactional
    public void createTaskCompletedNotification(Task task) {
        NotificationSettings settings = getSettings(task);

        if (settings != null && !settings.isNotifyCompletedTasks()) {
            return;
        }

        createNotification(task, "TASK_COMPLETED", OffsetDateTime.now());
    }

    @Transactional
    public void createTaskRescheduledNotification(Task task) {
        NotificationSettings settings = getSettings(task);

        if (settings != null && !settings.isNotifyRescheduledTasks()) {
            return;
        }

        createNotification(task, "TASK_RESCHEDULED", OffsetDateTime.now());
    }

    @Transactional
    public void createEventNotification(Event event) {
        NotificationSettings settings =
                notificationSettingsRepository
                        .findByUserId(event.getUser().getId())
                        .orElse(null);

        if (settings != null && !settings.isNotifyEvents()) {
            return;
        }

        Notification notification = new Notification();

        notification.setUser(event.getUser());
        notification.setEvent(event);
        notification.setType("NEW_EVENT");
        notification.setChannel(NotificationChannel.TELEGRAM);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setScheduledAt(OffsetDateTime.now());

        notificationRepository.save(notification);
    }

    @Transactional
    public void createEventRescheduledNotification(Event event) {
        NotificationSettings settings =
                notificationSettingsRepository
                        .findByUserId(event.getUser().getId())
                        .orElse(null);

        if (settings != null && !settings.isNotifyEvents()) {
            return;
        }

        Notification notification = new Notification();

        notification.setUser(event.getUser());
        notification.setEvent(event);
        notification.setType("EVENT_RESCHEDULED");
        notification.setChannel(NotificationChannel.TELEGRAM);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setScheduledAt(OffsetDateTime.now());

        notificationRepository.save(notification);
    }

    @Transactional
    public void createDeadlineNotifications(Task task) {
        if (task.getDueAt() == null
                || task.getStatus() == null
                || task.getStatus().name().equals("COMPLETED")
                || task.getStatus().name().equals("CANCELLED")) {
            return;
        }

        NotificationSettings settings = getSettings(task);

        if (settings == null || !settings.isNotifyDeadlines()) {
            return;
        }

        OffsetDateTime now = OffsetDateTime.now();

        if (settings.isDeadline24h()) {
            createDeadlineNotification(
                    task,
                    "DEADLINE_24H",
                    task.getDueAt().minusHours(24),
                    now
            );
        }

        if (settings.isDeadline1h()) {
            createDeadlineNotification(
                    task,
                    "DEADLINE_1H",
                    task.getDueAt().minusHours(1),
                    now
            );
        }

        if (settings.isDeadline15m()) {
            createDeadlineNotification(
                    task,
                    "DEADLINE_15M",
                    task.getDueAt().minusMinutes(15),
                    now
            );
        }
    }

    private void createDeadlineNotification(
            Task task,
            String type,
            OffsetDateTime scheduledAt,
            OffsetDateTime now
    ) {
        // Не создаём напоминания, время которых уже прошло.
        if (!scheduledAt.isAfter(now)) {
            return;
        }

        boolean alreadyExists =
                notificationRepository.existsByTaskIdAndTypeAndScheduledAt(
                        task.getId(),
                        type,
                        scheduledAt
                );

        if (!alreadyExists) {
            createNotification(task, type, scheduledAt);
        }
    }

    private NotificationSettings getSettings(Task task) {
        return notificationSettingsRepository
                .findByUserId(task.getUser().getId())
                .orElse(null);
    }

    private void createNotification(
            Task task,
            String type,
            OffsetDateTime scheduledAt
    ) {
        Notification notification = new Notification();

        notification.setUser(task.getUser());
        notification.setTask(task);
        notification.setType(type);
        notification.setChannel(NotificationChannel.TELEGRAM);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setScheduledAt(scheduledAt);

        notificationRepository.save(notification);
    }

    @Transactional
    public void createRestReminder(PomodoroSession session) {
        NotificationSettings settings =
                notificationSettingsRepository
                        .findByUserId(session.getUser().getId())
                        .orElse(null);

        if (settings != null && !settings.isNotifyRest()) {
            return;
        }

        OffsetDateTime scheduledAt = session.getStartedAt()
                .plusSeconds(session.getPlannedWorkSeconds());

        if (!scheduledAt.isAfter(OffsetDateTime.now())) {
            return;
        }

        Notification notification = new Notification();

        notification.setUser(session.getUser());
        notification.setTask(session.getTask());
        notification.setType("REST_REMINDER");
        notification.setChannel(NotificationChannel.TELEGRAM);
        notification.setStatus(NotificationStatus.PENDING);
        notification.setScheduledAt(scheduledAt);

        notificationRepository.save(notification);
    }

    @Transactional
    public void cancelRestReminder(PomodoroSession session) {
        OffsetDateTime scheduledAt = session.getStartedAt()
                .plusSeconds(session.getPlannedWorkSeconds());

        notificationRepository
                .findByUserIdAndTypeAndStatusAndScheduledAt(
                        session.getUser().getId(),
                        "REST_REMINDER",
                        NotificationStatus.PENDING,
                        scheduledAt
                )
                .ifPresent(notification -> {
                    notification.setStatus(NotificationStatus.CANCELLED);
                    notificationRepository.save(notification);
                });
    }
}
