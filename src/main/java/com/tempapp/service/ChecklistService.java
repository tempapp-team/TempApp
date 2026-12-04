package com.tempapp.service;

import com.tempapp.dto.ChecklistCreateRequest;
import com.tempapp.dto.ChecklistResponse;
import com.tempapp.dto.ChecklistUpdateRequest;
import com.tempapp.entity.Checklist;
import com.tempapp.entity.Task;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.ChecklistRepository;
import com.tempapp.repository.TaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ChecklistService {

    private final ChecklistRepository checklistRepository;
    private final TaskRepository taskRepository;

    public ChecklistService(
            ChecklistRepository checklistRepository,
            TaskRepository taskRepository
    ) {
        this.checklistRepository = checklistRepository;
        this.taskRepository = taskRepository;
    }

    // Создание чек-листа
    @Transactional
    public ChecklistResponse createChecklist(
            UUID userId,
            UUID taskId,
            ChecklistCreateRequest request
    ) {
        // Проверяем, что задача принадлежит текущему пользователю
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        Checklist checklist = new Checklist();

        checklist.setUserId(userId);
        checklist.setTask(task);
        checklist.setTitle(request.getTitle());
        checklist.setPosition(
                request.getPosition() != null
                        ? request.getPosition()
                        : 0
        );

        Checklist savedChecklist = checklistRepository.save(checklist);

        return mapToResponse(savedChecklist);
    }

    // Получение всех чек-листов задачи
    @Transactional(readOnly = true)
    public List<ChecklistResponse> getChecklists(
            UUID userId,
            UUID taskId
    ) {
        // Проверяем владельца задачи
        taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        return checklistRepository
                .findAllByUserIdAndTask_Id(userId, taskId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Изменение чек-листа
    @Transactional
    public ChecklistResponse updateChecklist(
            UUID userId,
            UUID checklistId,
            ChecklistUpdateRequest request
    ) {
        Checklist checklist = checklistRepository
                .findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        checklist.setTitle(request.getTitle());

        if (request.getPosition() != null) {
            checklist.setPosition(request.getPosition());
        }

        Checklist updatedChecklist = checklistRepository.save(checklist);

        return mapToResponse(updatedChecklist);
    }

    // Удаление чек-листа
    @Transactional
    public void deleteChecklist(UUID userId, UUID checklistId) {

        Checklist checklist = checklistRepository
                .findByIdAndUserId(checklistId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Чек-лист не найден")
                );

        checklistRepository.delete(checklist);
    }

    // Преобразование Entity в DTO
    private ChecklistResponse mapToResponse(Checklist checklist) {

        ChecklistResponse response = new ChecklistResponse();

        response.setId(checklist.getId());
        response.setTaskId(checklist.getTask().getId());
        response.setTitle(checklist.getTitle());
        response.setPosition(checklist.getPosition());
        response.setCreatedAt(checklist.getCreatedAt());

        return response;
    }
}