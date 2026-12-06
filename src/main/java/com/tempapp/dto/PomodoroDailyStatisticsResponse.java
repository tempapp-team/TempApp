package com.tempapp.dto;

import java.time.LocalDate;

public class PomodoroDailyStatisticsResponse {

    private LocalDate date;
    private long completedSessions;
    private long totalWorkSeconds;
    private long totalBreakSeconds;

    public PomodoroDailyStatisticsResponse() {
    }

    public PomodoroDailyStatisticsResponse(
            LocalDate date,
            long completedSessions,
            long totalWorkSeconds,
            long totalBreakSeconds
    ) {
        this.date = date;
        this.completedSessions = completedSessions;
        this.totalWorkSeconds = totalWorkSeconds;
        this.totalBreakSeconds = totalBreakSeconds;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    public long getTotalBreakSeconds() {
        return totalBreakSeconds;
    }

    public void setTotalBreakSeconds(long totalBreakSeconds) {
        this.totalBreakSeconds = totalBreakSeconds;
    }
}