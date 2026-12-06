package com.tempapp.dto;

import java.util.UUID;

public class PomodoroTaskStatisticsResponse {

    private UUID taskId;
    private String taskTitle;
    private long completedSessions;
    private long totalWorkSeconds;

    public PomodoroTaskStatisticsResponse() {
    }

    public PomodoroTaskStatisticsResponse(
            UUID taskId,
            String taskTitle,
            long completedSessions,
            long totalWorkSeconds
    ) {
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.completedSessions = completedSessions;
        this.totalWorkSeconds = totalWorkSeconds;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public long getCompletedSessions() {
        return completedSessions;
    }

    public void setCompletedSessions(long completedSessions) {
        this.completedSessions = completedSessions;
    }

    public long getTotalWorkSeconds() {
        return totalWorkSeconds;
    }

    public void setTotalWorkSeconds(long totalWorkSeconds) {
        this.totalWorkSeconds = totalWorkSeconds;
    }
}