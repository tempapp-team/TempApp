
package com.tempapp.repository;

import com.tempapp.entity.Checklist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistRepository
        extends JpaRepository<Checklist, UUID> {

    List<Checklist> findAllByUserId(UUID userId);

    List<Checklist> findAllByTask_Id(UUID taskId);

    List<Checklist> findAllByUserIdAndTask_Id(UUID userId, UUID taskId);

    Optional<Checklist> findByIdAndUserId(UUID id, UUID userId);

    void deleteAllByUserId(UUID userId);
}
