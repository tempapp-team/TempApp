
package com.tempapp.repository;

import com.tempapp.entity.TaskTag;
import com.tempapp.entity.TaskTagId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskTagRepository
        extends JpaRepository<TaskTag, TaskTagId> {

    List<TaskTag> findAllByUserId(UUID userId);

    List<TaskTag> findAllById_TaskId(UUID taskId);

    List<TaskTag> findAllById_TagId(UUID tagId);

    void deleteAllByUserId(UUID userId);
}
