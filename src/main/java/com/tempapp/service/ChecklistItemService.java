
package com.tempapp.service;

import com.tempapp.dto.ChecklistItemCreateRequest;
import com.tempapp.dto.ChecklistItemResponse;
import com.tempapp.dto.ChecklistItemUpdateRequest;
import com.tempapp.entity.Checklist;
import com.tempapp.entity.ChecklistItem;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.ChecklistItemRepository;
import com.tempapp.repository.ChecklistRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ChecklistItemService {

    private final ChecklistItemRepository checklistItemRepository;
    private final ChecklistRepository checklistRepository;

    public ChecklistItemService(
            ChecklistItemRepository checklistItemRepository,
            ChecklistRepository checklistRepository
    ) {
        this.checklistItemRepository = checklistItemRepository;
        this.checklistRepository = checklistRepository;
    }

    @Transactional
    public ChecklistItemResponse createItem(
            UUID userId,
            UUID checklistId,
            ChecklistItemCreateRequest request
    ) {
        Checklist checklist = checklistRepository
                .findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        ChecklistItem item = new ChecklistItem();
        item.setUserId(userId);
        item.setChecklist(checklist);
        item.setContent(request.getContent());
        item.setCompleted(false);
        item.setPosition(
                request.getPosition() != null ? request.getPosition() : 0
        );

        return mapToResponse(checklistItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ChecklistItemResponse> getItems(
            UUID userId,
            UUID checklistId
    ) {
        checklistRepository.findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        return checklistItemRepository
                .findAllByUserIdAndChecklist_IdOrderByPositionAsc(
                        userId,
                        checklistId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ChecklistItemResponse updateItem(
            UUID userId,
            UUID checklistId,
            UUID itemId,
            ChecklistItemUpdateRequest request
    ) {
        checklistRepository.findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        ChecklistItem item = checklistItemRepository
                .findByIdAndUserId(itemId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пункт чек-листа не найден")
                );

        if (!item.getChecklist().getId().equals(checklistId)) {
            throw new ResourceNotFoundException("Пункт чек-листа не найден");
        }

        item.setContent(request.getContent());

        if (request.getCompleted() != null) {
            item.setCompleted(request.getCompleted());

            if (request.getCompleted()) {
                if (item.getCompletedAt() == null) {
                    item.setCompletedAt(OffsetDateTime.now());
                }
            } else {
                item.setCompletedAt(null);
            }
        }

        if (request.getPosition() != null) {
            item.setPosition(request.getPosition());
        }

        return mapToResponse(checklistItemRepository.save(item));
    }

    @Transactional
    public void deleteItem(
            UUID userId,
            UUID checklistId,
            UUID itemId
    ) {
        checklistRepository.findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        ChecklistItem item = checklistItemRepository
                .findByIdAndUserId(itemId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пункт чек-листа не найден")
                );

        if (!item.getChecklist().getId().equals(checklistId)) {
            throw new ResourceNotFoundException("Пункт чек-листа не найден");
        }

        checklistItemRepository.delete(item);
    }

    private ChecklistItemResponse mapToResponse(ChecklistItem item) {
        ChecklistItemResponse response = new ChecklistItemResponse();

        response.setId(item.getId());
        response.setChecklistId(item.getChecklist().getId());
        response.setContent(item.getContent());
        response.setCompleted(item.isCompleted());
        response.setPosition(item.getPosition());
        response.setCompletedAt(item.getCompletedAt());
        response.setCreatedAt(item.getCreatedAt());

        return response;
    }
}
