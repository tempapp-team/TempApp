
package com.tempapp.dto;

import com.tempapp.enums.NotificationChannel;
import com.tempapp.enums.NotificationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public class NotificationResponse {

    private UUID id;
    private UUID taskId;
    private UUID eventId;
    private String type;
    private NotificationChannel channel;
    private NotificationStatus status;
    private OffsetDateTime scheduledAt;
    private OffsetDateTime sentAt;
    private String errorMessage;
    private OffsetDateTime createdAt;

    public NotificationResponse() {
    }

    public NotificationResponse(
            UUID id,
            UUID taskId,
            UUID eventId,
            String type,
            NotificationChannel channel,
            NotificationStatus status,
            OffsetDateTime scheduledAt,
            OffsetDateTime sentAt,
            String errorMessage,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.taskId = taskId;
        this.eventId = eventId;
        this.type = type;
        this.channel = channel;
        this.status = status;
        this.scheduledAt = scheduledAt;
        this.sentAt = sentAt;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getType() {
        return type;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public OffsetDateTime getScheduledAt() {
        return scheduledAt;
    }

    public OffsetDateTime getSentAt() {
        return sentAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
