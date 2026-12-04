
package com.tempapp.repository;

import com.tempapp.entity.TaskTag;
import com.tempapp.entity.TaskTagId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskTagRepository
        extends JpaRepository<TaskTag, TaskTagId> {

    List<TaskTag> findAllByUserId(UUID userId);

    List<TaskTag> findAllById_TaskId(UUID taskId);

    List<TaskTag> findAllById_TagId(UUID tagId);

    Optional<TaskTag> findByIdAndUserId(TaskTagId id, UUID userId);

    boolean existsByIdAndUserId(TaskTagId id, UUID userId);

    void deleteByIdAndUserId(TaskTagId id, UUID userId);

    void deleteAllByUserId(UUID userId);

    void deleteAllById_TagId(UUID tagId);
}
