
package com.tempapp.entity;

import com.tempapp.enums.PomodoroStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pomodoro_sessions")
public class PomodoroSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PomodoroStatus status = PomodoroStatus.RUNNING;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "paused_at")
    private OffsetDateTime pausedAt;

    @Column(name = "ended_at")
    private OffsetDateTime endedAt;

    @Column(name = "planned_work_seconds", nullable = false)
    private Integer plannedWorkSeconds = 1500;

    @Column(name = "planned_break_seconds", nullable = false)
    private Integer plannedBreakSeconds = 300;

    @Column(name = "actual_work_seconds", nullable = false)
    private Integer actualWorkSeconds = 0;

    @Column(name = "actual_break_seconds", nullable = false)
    private Integer actualBreakSeconds = 0;

    @Column(name = "save_partial_result", nullable = false)
    private boolean savePartialResult = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public PomodoroSession() {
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

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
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
}
