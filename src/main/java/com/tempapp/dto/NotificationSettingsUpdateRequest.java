
package com.tempapp.dto;

import java.time.LocalTime;

public class NotificationSettingsUpdateRequest {

    private boolean notifyNewTasks;
    private boolean notifyDeadlines;
    private boolean notifyCompletedTasks;
    private boolean notifyRescheduledTasks;
    private boolean notifyEvents;
    private boolean notifyRest;

    private boolean deadline24h;
    private boolean deadline1h;
    private boolean deadline15m;

    private LocalTime quietHoursStart;
    private LocalTime quietHoursEnd;

    private Integer maxNotificationsPerDay;

    private boolean use24HourFormat;

    public boolean isNotifyNewTasks() {
        return notifyNewTasks;
    }

    public void setNotifyNewTasks(boolean notifyNewTasks) {
        this.notifyNewTasks = notifyNewTasks;
    }

    public boolean isNotifyDeadlines() {
        return notifyDeadlines;
    }

    public void setNotifyDeadlines(boolean notifyDeadlines) {
        this.notifyDeadlines = notifyDeadlines;
    }

    public boolean isNotifyCompletedTasks() {
        return notifyCompletedTasks;
    }

    public void setNotifyCompletedTasks(boolean notifyCompletedTasks) {
        this.notifyCompletedTasks = notifyCompletedTasks;
    }

    public boolean isNotifyRescheduledTasks() {
        return notifyRescheduledTasks;
    }

    public void setNotifyRescheduledTasks(boolean notifyRescheduledTasks) {
        this.notifyRescheduledTasks = notifyRescheduledTasks;
    }

    public boolean isNotifyEvents() {
        return notifyEvents;
    }

    public void setNotifyEvents(boolean notifyEvents) {
        this.notifyEvents = notifyEvents;
    }

    public boolean isNotifyRest() {
        return notifyRest;
    }

    public void setNotifyRest(boolean notifyRest) {
        this.notifyRest = notifyRest;
    }

    public boolean isDeadline24h() {
        return deadline24h;
    }

    public void setDeadline24h(boolean deadline24h) {
        this.deadline24h = deadline24h;
    }

    public boolean isDeadline1h() {
        return deadline1h;
    }

    public void setDeadline1h(boolean deadline1h) {
        this.deadline1h = deadline1h;
    }

    public boolean isDeadline15m() {
        return deadline15m;
    }

    public void setDeadline15m(boolean deadline15m) {
        this.deadline15m = deadline15m;
    }

    public LocalTime getQuietHoursStart() {
        return quietHoursStart;
    }

    public void setQuietHoursStart(LocalTime quietHoursStart) {
        this.quietHoursStart = quietHoursStart;
    }

    public LocalTime getQuietHoursEnd() {
        return quietHoursEnd;
    }

    public void setQuietHoursEnd(LocalTime quietHoursEnd) {
        this.quietHoursEnd = quietHoursEnd;
    }

    public Integer getMaxNotificationsPerDay() {
        return maxNotificationsPerDay;
    }

    public void setMaxNotificationsPerDay(Integer maxNotificationsPerDay) {
        this.maxNotificationsPerDay = maxNotificationsPerDay;
    }

    public boolean isUse24HourFormat() {
        return use24HourFormat;
    }

    public void setUse24HourFormat(boolean use24HourFormat) {
        this.use24HourFormat = use24HourFormat;
    }
}
