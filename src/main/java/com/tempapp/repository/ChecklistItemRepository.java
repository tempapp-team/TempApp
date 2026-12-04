
package com.tempapp.repository;

import com.tempapp.entity.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChecklistItemRepository
        extends JpaRepository<ChecklistItem, UUID> {

    List<ChecklistItem> findAllByUserId(UUID userId);

    List<ChecklistItem> findAllByChecklist_IdOrderByPositionAsc(UUID checklistId);

    List<ChecklistItem> findAllByUserIdAndChecklist_IdOrderByPositionAsc(
            UUID userId,
            UUID checklistId
    );

    Optional<ChecklistItem> findByIdAndUserId(UUID id, UUID userId);

    void deleteAllByUserId(UUID userId);
}
