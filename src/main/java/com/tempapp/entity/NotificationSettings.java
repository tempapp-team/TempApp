
package com.tempapp.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "notification_settings")
public class NotificationSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "notify_new_tasks", nullable = false)
    private boolean notifyNewTasks = true;

    @Column(name = "notify_deadlines", nullable = false)
    private boolean notifyDeadlines = true;

    @Column(name = "notify_completed_tasks", nullable = false)
    private boolean notifyCompletedTasks = true;

    @Column(name = "notify_rescheduled_tasks", nullable = false)
    private boolean notifyRescheduledTasks = true;

    @Column(name = "notify_events", nullable = false)
    private boolean notifyEvents = true;

    @Column(name = "notify_rest", nullable = false)
    private boolean notifyRest = true;

    @Column(name = "deadline_24h", nullable = false)
    private boolean deadline24h = true;

    @Column(name = "deadline_1h", nullable = false)
    private boolean deadline1h = true;

    @Column(name = "deadline_15m", nullable = false)
    private boolean deadline15m = true;

    @Column(name = "quiet_hours_start")
    private LocalTime quietHoursStart;

    @Column(name = "quiet_hours_end")
    private LocalTime quietHoursEnd;

    @Column(name = "max_notifications_per_day", nullable = false)
    private Integer maxNotificationsPerDay = 20;

    @Column(name = "use_24_hour_format", nullable = false)
    private boolean use24HourFormat = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public NotificationSettings() {
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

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

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
