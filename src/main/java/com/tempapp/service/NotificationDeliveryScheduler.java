
package com.tempapp.service;

import com.tempapp.entity.Notification;
import com.tempapp.entity.NotificationSettings;
import com.tempapp.enums.NotificationStatus;
import com.tempapp.repository.NotificationRepository;
import com.tempapp.repository.NotificationSettingsRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

@Component
public class NotificationDeliveryScheduler {

    private final NotificationRepository notificationRepository;
    private final NotificationSettingsRepository notificationSettingsRepository;
    private final NotificationDeliveryService notificationDeliveryService;

    public NotificationDeliveryScheduler(
            NotificationRepository notificationRepository,
            NotificationSettingsRepository notificationSettingsRepository,
            NotificationDeliveryService notificationDeliveryService
    ) {
        this.notificationRepository = notificationRepository;
        this.notificationSettingsRepository = notificationSettingsRepository;
        this.notificationDeliveryService = notificationDeliveryService;
    }

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void processNotifications() {
        OffsetDateTime now = OffsetDateTime.now();

        List<Notification> notifications =
                notificationRepository.findAllByStatusAndScheduledAtLessThanEqual(
                        NotificationStatus.PENDING,
                        now
                );

        for (Notification notification : notifications) {
            processNotification(notification, now);
        }
    }

    private void processNotification(Notification notification, OffsetDateTime now) {
        NotificationSettings settings =
                notificationSettingsRepository
                        .findByUserId(notification.getUser().getId())
                        .orElse(null);

        if (settings != null) {
            if (isQuietHours(settings, now)) {
                notification.setScheduledAt(getQuietHoursEnd(settings, now));
                notificationRepository.save(notification);
                return;
            }

            Integer dailyLimit = settings.getMaxNotificationsPerDay();

            if (dailyLimit != null && dailyLimit > 0) {
                OffsetDateTime dayStart = now.toLocalDate()
                        .atStartOfDay()
                        .atOffset(now.getOffset());

                OffsetDateTime nextDayStart = dayStart.plusDays(1);

                long sentToday =
                        notificationRepository
                                .countByUserIdAndStatusAndSentAtGreaterThanEqualAndSentAtLessThan(
                                        notification.getUser().getId(),
                                        NotificationStatus.SENT,
                                        dayStart,
                                        nextDayStart
                                );

                if (sentToday >= dailyLimit) {
                    notification.setScheduledAt(nextDayStart);
                    notificationRepository.save(notification);
                    return;
                }
            }
        }

        try {
            notificationDeliveryService.send(notification);

            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(OffsetDateTime.now());
            notification.setErrorMessage(null);

        } catch (Exception exception) {
            notification.setStatus(NotificationStatus.FAILED);

            String errorMessage = exception.getMessage();

            notification.setErrorMessage(
                    errorMessage != null
                            ? errorMessage
                            : "Не удалось отправить уведомление"
            );
        }

        notificationRepository.save(notification);
    }

    private boolean isQuietHours(
            NotificationSettings settings,
            OffsetDateTime now
    ) {
        LocalTime start = settings.getQuietHoursStart();
        LocalTime end = settings.getQuietHoursEnd();

        if (start == null || end == null) {
            return false;
        }

        LocalTime current = now.toLocalTime();

        if (start.isBefore(end)) {
            return !current.isBefore(start) && current.isBefore(end);
        }

        return !current.isBefore(start) || current.isBefore(end);
    }

    private OffsetDateTime getQuietHoursEnd(
            NotificationSettings settings,
            OffsetDateTime now
    ) {
        LocalTime start = settings.getQuietHoursStart();
        LocalTime end = settings.getQuietHoursEnd();
        LocalTime current = now.toLocalTime();

        LocalDate endDate = now.toLocalDate();

        if (start.isAfter(end) && !current.isBefore(start)) {
            endDate = endDate.plusDays(1);
        }

        return endDate.atTime(end).atOffset(now.getOffset());
    }
}
