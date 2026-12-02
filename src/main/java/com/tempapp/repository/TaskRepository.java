
package com.tempapp.repository;

import com.tempapp.entity.Task;
import com.tempapp.enums.TaskStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    List<Task> findAllByUserId(UUID userId);

    Optional<Task> findByIdAndUserId(UUID id, UUID userId);

    List<Task> findAllByUserIdAndStatus(
            UUID userId,
            TaskStatus status
    );

    List<Task> findAllByParentTaskId(UUID parentTaskId);

    List<Task> findAllByUserIdAndParentTaskIsNull(UUID userId);
}
