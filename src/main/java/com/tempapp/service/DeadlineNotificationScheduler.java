
package com.tempapp.service;

import com.tempapp.entity.Task;
import com.tempapp.enums.TaskStatus;
import com.tempapp.repository.TaskRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class DeadlineNotificationScheduler {

    private final TaskRepository taskRepository;
    private final NotificationService notificationService;

    public DeadlineNotificationScheduler(
            TaskRepository taskRepository,
            NotificationService notificationService
    ) {
        this.taskRepository = taskRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void processDeadlineNotifications() {
        OffsetDateTime now = OffsetDateTime.now();

        OffsetDateTime end = now.plusHours(48);

        List<Task> tasks = taskRepository.findAllByStatusInAndDueAtBetween(
                List.of(TaskStatus.NEW, TaskStatus.IN_PROGRESS),
                now,
                end
        );

        for (Task task : tasks) {
            notificationService.createDeadlineNotifications(task);
        }
    }
}
