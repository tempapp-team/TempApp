package com.tempapp.dto;

import java.time.LocalDate;
import java.util.List;

public class PomodoroWeeklyStatisticsResponse {

    private LocalDate startDate;
    private LocalDate endDate;
    private long completedSessions;
    private long totalWorkSeconds;
    private long totalBreakSeconds;
    private List<PomodoroDailyStatisticsResponse> dailyStatistics;

    public PomodoroWeeklyStatisticsResponse() {
    }

    public PomodoroWeeklyStatisticsResponse(
            LocalDate startDate,
            LocalDate endDate,
            long completedSessions,
            long totalWorkSeconds,
            long totalBreakSeconds,
            List<PomodoroDailyStatisticsResponse> dailyStatistics
    ) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.completedSessions = completedSessions;
        this.totalWorkSeconds = totalWorkSeconds;
        this.totalBreakSeconds = totalBreakSeconds;
        this.dailyStatistics = dailyStatistics;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

    public List<PomodoroDailyStatisticsResponse> getDailyStatistics() {
        return dailyStatistics;
    }

    public void setDailyStatistics(
            List<PomodoroDailyStatisticsResponse> dailyStatistics
    ) {
        this.dailyStatistics = dailyStatistics;
    }
}