
package com.tempapp.service;

import com.tempapp.dto.NotificationResponse;
import com.tempapp.entity.Notification;
import com.tempapp.entity.User;
import com.tempapp.repository.NotificationRepository;
import com.tempapp.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationQueryService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Пользователь не найден")
                );

        List<Notification> notifications =
                notificationRepository.findAllByUserIdOrderByScheduledAtDesc(user.getId());

        return notifications.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private NotificationResponse mapToResponse(Notification notification) {
        UUID taskId = notification.getTask() != null
                ? notification.getTask().getId()
                : null;

        UUID eventId = notification.getEvent() != null
                ? notification.getEvent().getId()
                : null;

        return new NotificationResponse(
                notification.getId(),
                taskId,
                eventId,
                notification.getType(),
                notification.getChannel(),
                notification.getStatus(),
                notification.getScheduledAt(),
                notification.getSentAt(),
                notification.getErrorMessage(),
                notification.getCreatedAt()
        );
    }
}
