
package com.tempapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "task_tags")
public class TaskTag {

    @EmbeddedId
    private TaskTagId id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    public TaskTag() {
    }

    public TaskTag(TaskTagId id, UUID userId) {
        this.id = id;
        this.userId = userId;
    }

    public TaskTagId getId() {
        return id;
    }

    public void setId(TaskTagId id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}
