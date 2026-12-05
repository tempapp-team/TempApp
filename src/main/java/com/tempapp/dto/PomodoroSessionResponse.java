
package com.tempapp.dto;

import com.tempapp.enums.PomodoroStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public class PomodoroSessionResponse {

    private UUID id;
    private UUID taskId;
    private PomodoroStatus status;
    private OffsetDateTime startedAt;
    private OffsetDateTime pausedAt;
    private OffsetDateTime endedAt;
    private Integer plannedWorkSeconds;
    private Integer plannedBreakSeconds;
    private Integer actualWorkSeconds;
    private Integer actualBreakSeconds;
    private boolean savePartialResult;
    private OffsetDateTime createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public PomodoroStatus getStatus() {
        return status;
    }

    public void setStatus(PomodoroStatus status) {
        this.status = status;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(OffsetDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public OffsetDateTime getPausedAt() {
        return pausedAt;
    }

    public void setPausedAt(OffsetDateTime pausedAt) {
        this.pausedAt = pausedAt;
    }

    public OffsetDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(OffsetDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public Integer getPlannedWorkSeconds() {
        return plannedWorkSeconds;
    }

    public void setPlannedWorkSeconds(Integer plannedWorkSeconds) {
        this.plannedWorkSeconds = plannedWorkSeconds;
    }

    public Integer getPlannedBreakSeconds() {
        return plannedBreakSeconds;
    }

    public void setPlannedBreakSeconds(Integer plannedBreakSeconds) {
        this.plannedBreakSeconds = plannedBreakSeconds;
    }

    public Integer getActualWorkSeconds() {
        return actualWorkSeconds;
    }

    public void setActualWorkSeconds(Integer actualWorkSeconds) {
        this.actualWorkSeconds = actualWorkSeconds;
    }

    public Integer getActualBreakSeconds() {
        return actualBreakSeconds;
    }

    public void setActualBreakSeconds(Integer actualBreakSeconds) {
        this.actualBreakSeconds = actualBreakSeconds;
    }

    public boolean isSavePartialResult() {
        return savePartialResult;
    }

    public void setSavePartialResult(boolean savePartialResult) {
        this.savePartialResult = savePartialResult;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
