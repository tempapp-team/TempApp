
package com.tempapp.service;

import com.tempapp.dto.NotificationSettingsResponse;
import com.tempapp.dto.NotificationSettingsUpdateRequest;
import com.tempapp.entity.NotificationSettings;
import com.tempapp.entity.User;
import com.tempapp.repository.NotificationSettingsRepository;
import com.tempapp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificationSettingsService {

    private final NotificationSettingsRepository notificationSettingsRepository;
    private final UserRepository userRepository;

    public NotificationSettingsService(
            NotificationSettingsRepository notificationSettingsRepository,
            UserRepository userRepository
    ) {
        this.notificationSettingsRepository = notificationSettingsRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public NotificationSettingsResponse getSettings(String email) {
        User user = findUserByEmail(email);

        NotificationSettings settings = getOrCreateSettings(user);

        return mapToResponse(settings);
    }

    @Transactional
    public NotificationSettingsResponse updateSettings(
            String email,
            NotificationSettingsUpdateRequest request
    ) {
        User user = findUserByEmail(email);

        validateRequest(request);

        NotificationSettings settings = getOrCreateSettings(user);

        settings.setNotifyNewTasks(request.isNotifyNewTasks());
        settings.setNotifyDeadlines(request.isNotifyDeadlines());
        settings.setNotifyCompletedTasks(request.isNotifyCompletedTasks());
        settings.setNotifyRescheduledTasks(request.isNotifyRescheduledTasks());
        settings.setNotifyEvents(request.isNotifyEvents());
        settings.setNotifyRest(request.isNotifyRest());

        settings.setDeadline24h(request.isDeadline24h());
        settings.setDeadline1h(request.isDeadline1h());
        settings.setDeadline15m(request.isDeadline15m());

        settings.setQuietHoursStart(request.getQuietHoursStart());
        settings.setQuietHoursEnd(request.getQuietHoursEnd());

        settings.setMaxNotificationsPerDay(request.getMaxNotificationsPerDay());
        settings.setUse24HourFormat(request.isUse24HourFormat());

        NotificationSettings savedSettings =
                notificationSettingsRepository.save(settings);

        return mapToResponse(savedSettings);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private NotificationSettings getOrCreateSettings(User user) {
        return notificationSettingsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    NotificationSettings settings = new NotificationSettings();
                    settings.setUser(user);
                    return notificationSettingsRepository.save(settings);
                });
    }

    private void validateRequest(NotificationSettingsUpdateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request body must not be empty"
            );
        }

        if (request.getMaxNotificationsPerDay() == null
                || request.getMaxNotificationsPerDay() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum notifications per day must be greater than zero"
            );
        }

        boolean hasQuietHoursStart = request.getQuietHoursStart() != null;
        boolean hasQuietHoursEnd = request.getQuietHoursEnd() != null;

        if (hasQuietHoursStart != hasQuietHoursEnd) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Both quiet hours start and end must be specified"
            );
        }
    }

    private NotificationSettingsResponse mapToResponse(
            NotificationSettings settings
    ) {
        NotificationSettingsResponse response = new NotificationSettingsResponse();

        response.setNotifyNewTasks(settings.isNotifyNewTasks());
        response.setNotifyDeadlines(settings.isNotifyDeadlines());
        response.setNotifyCompletedTasks(settings.isNotifyCompletedTasks());
        response.setNotifyRescheduledTasks(settings.isNotifyRescheduledTasks());
        response.setNotifyEvents(settings.isNotifyEvents());
        response.setNotifyRest(settings.isNotifyRest());

        response.setDeadline24h(settings.isDeadline24h());
        response.setDeadline1h(settings.isDeadline1h());
        response.setDeadline15m(settings.isDeadline15m());

        response.setQuietHoursStart(settings.getQuietHoursStart());
        response.setQuietHoursEnd(settings.getQuietHoursEnd());

        response.setMaxNotificationsPerDay(settings.getMaxNotificationsPerDay());
        response.setUse24HourFormat(settings.isUse24HourFormat());

        return response;
    }
}
