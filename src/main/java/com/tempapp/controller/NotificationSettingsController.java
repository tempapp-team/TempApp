
package com.tempapp.controller;

import com.tempapp.dto.NotificationSettingsResponse;
import com.tempapp.dto.NotificationSettingsUpdateRequest;
import com.tempapp.service.NotificationSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications/settings")
public class NotificationSettingsController {

    private final NotificationSettingsService notificationSettingsService;

    public NotificationSettingsController(
            NotificationSettingsService notificationSettingsService
    ) {
        this.notificationSettingsService = notificationSettingsService;
    }

    @GetMapping
    public ResponseEntity<NotificationSettingsResponse> getSettings(
            Authentication authentication
    ) {
        NotificationSettingsResponse response =
                notificationSettingsService.getSettings(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<NotificationSettingsResponse> updateSettings(
            Authentication authentication,
            @RequestBody NotificationSettingsUpdateRequest request
    ) {
        NotificationSettingsResponse response =
                notificationSettingsService.updateSettings(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }
}
