
package com.tempapp.service;

import com.tempapp.dto.TagResponse;
import com.tempapp.entity.Tag;
import com.tempapp.entity.Task;
import com.tempapp.entity.TaskTag;
import com.tempapp.entity.TaskTagId;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.TagRepository;
import com.tempapp.repository.TaskRepository;
import com.tempapp.repository.TaskTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskTagService {

    private final TaskTagRepository taskTagRepository;
    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;

    public TaskTagService(
            TaskTagRepository taskTagRepository,
            TaskRepository taskRepository,
            TagRepository tagRepository
    ) {
        this.taskTagRepository = taskTagRepository;
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional
    public void addTagToTask(UUID userId, UUID taskId, UUID tagId) {

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        Tag tag = tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Тег не найден")
                );

        TaskTagId taskTagId = new TaskTagId(taskId, tagId);

        if (taskTagRepository.existsById(taskTagId)) {
            throw new IllegalArgumentException(
                    "Этот тег уже привязан к задаче"
            );
        }

        TaskTag taskTag = new TaskTag(taskTagId, userId);

        taskTagRepository.save(taskTag);
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getTaskTags(UUID userId, UUID taskId) {

        taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        return taskTagRepository.findAllById_TaskId(taskId)
                .stream()
                .map(taskTag -> tagRepository
                        .findByIdAndUserId(
                                taskTag.getId().getTagId(),
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Тег не найден")
                        )
                )
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void removeTagFromTask(UUID userId, UUID taskId, UUID tagId) {

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        TaskTagId taskTagId = new TaskTagId(taskId, tagId);

        TaskTag taskTag = taskTagRepository
                .findByIdAndUserId(taskTagId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Связь между задачей и тегом не найдена"
                        )
                );

        taskTagRepository.delete(taskTag);
    }

    private TagResponse mapToResponse(Tag tag) {

        TagResponse response = new TagResponse();

        response.setId(tag.getId());
        response.setName(tag.getName());
        response.setCreatedAt(tag.getCreatedAt());

        return response;
    }
}
