
package com.tempapp.dto;

import com.tempapp.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

import java.time.OffsetDateTime;
import java.util.UUID;

public class TaskCreateRequest {

    @NotBlank(message = "Название задачи обязательно")
    @Size(max = 255, message = "Название задачи не должно превышать 255 символов")
    private String title;

    private String description;

    private TaskPriority priority;

    private boolean important;

    private boolean urgent;

    private OffsetDateTime dueAt;

    @Positive(message = "Продолжительность должна быть положительным числом")
    private Integer estimatedDurationMinutes;

    @Pattern(
            regexp = "DAILY|WEEKLY|MONTHLY",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Допустимые правила повторения: DAILY, WEEKLY, MONTHLY"
    )
    private String recurrenceRule;

    private UUID parentTaskId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public boolean isImportant() {
        return important;
    }

    public void setImportant(boolean important) {
        this.important = important;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    public OffsetDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(OffsetDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public Integer getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    public String getRecurrenceRule() {
        return recurrenceRule;
    }

    public void setRecurrenceRule(String recurrenceRule) {
        this.recurrenceRule = recurrenceRule;
    }

    public UUID getParentTaskId() {
        return parentTaskId;
    }

    public void setParentTaskId(UUID parentTaskId) {
        this.parentTaskId = parentTaskId;
    }
}
