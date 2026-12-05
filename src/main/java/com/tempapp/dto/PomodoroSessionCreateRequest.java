
package com.tempapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public class PomodoroSessionCreateRequest {

    private UUID taskId;

    @Min(value = 1, message = "Рабочая длительность должна быть положительной")
    private Integer plannedWorkSeconds = 1500;

    @Min(value = 0, message = "Длительность перерыва не может быть отрицательной")
    private Integer plannedBreakSeconds = 300;

    private boolean savePartialResult = false;

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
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

    public boolean isSavePartialResult() {
        return savePartialResult;
    }

    public void setSavePartialResult(boolean savePartialResult) {
        this.savePartialResult = savePartialResult;
    }
}
