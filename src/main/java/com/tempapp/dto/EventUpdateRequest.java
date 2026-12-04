
package com.tempapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public class EventUpdateRequest {

    @NotBlank(message = "Название события обязательно")
    @Size(max = 255, message = "Название не должно превышать 255 символов")
    private String title;

    private String description;

    @Size(max = 255, message = "Место проведения не должно превышать 255 символов")
    private String location;

    @Size(max = 30, message = "Цвет не должен превышать 30 символов")
    private String color;

    @NotNull(message = "Дата начала обязательна")
    private OffsetDateTime startAt;

    @NotNull(message = "Дата окончания обязательна")
    private OffsetDateTime endAt;

    private String recurrenceRule;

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public OffsetDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(OffsetDateTime startAt) {
        this.startAt = startAt;
    }

    public OffsetDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(OffsetDateTime endAt) {
        this.endAt = endAt;
    }

    public String getRecurrenceRule() {
        return recurrenceRule;
    }

    public void setRecurrenceRule(String recurrenceRule) {
        this.recurrenceRule = recurrenceRule;
    }
}
