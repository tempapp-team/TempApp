package com.tempapp.service;

import com.tempapp.dto.TagCreateRequest;
import com.tempapp.dto.TagResponse;
import com.tempapp.dto.TagUpdateRequest;
import com.tempapp.entity.Tag;
import com.tempapp.entity.User;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.TagRepository;
import com.tempapp.repository.UserRepository;
import com.tempapp.repository.TaskTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final TaskTagRepository taskTagRepository;

    public TagService(
            TagRepository tagRepository,
            UserRepository userRepository,
            TaskTagRepository taskTagRepository
    ) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.taskTagRepository = taskTagRepository;
    }

    // Создание тега
    @Transactional
    public TagResponse createTag(UUID userId, TagCreateRequest request) {

        String name = request.getName().trim();

        if (tagRepository.existsByUserIdAndName(userId, name)) {
            throw new IllegalArgumentException(
                    "Тег с таким названием уже существует"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                );

        Tag tag = new Tag();
        tag.setUser(user);
        tag.setName(name);

        Tag savedTag = tagRepository.save(tag);

        return mapToResponse(savedTag);
    }

    // Получение всех тегов пользователя
    @Transactional(readOnly = true)
    public List<TagResponse> getTags(UUID userId) {

        return tagRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Получение одного тега
    @Transactional(readOnly = true)
    public TagResponse getTag(UUID userId, UUID tagId) {

        Tag tag = findTag(userId, tagId);

        return mapToResponse(tag);
    }

    // Обновление тега
    @Transactional
    public TagResponse updateTag(
            UUID userId,
            UUID tagId,
            TagUpdateRequest request
    ) {

        Tag tag = findTag(userId, tagId);
        String name = request.getName().trim();

        if (!tag.getName().equals(name)
                && tagRepository.existsByUserIdAndName(userId, name)) {
            throw new IllegalArgumentException(
                    "Тег с таким названием уже существует"
            );
        }

        tag.setName(name);

        return mapToResponse(tagRepository.save(tag));
    }

    // Удаление тега
    @Transactional
    public void deleteTag(UUID userId, UUID tagId) {
        Tag tag = findTag(userId, tagId);

        taskTagRepository.deleteAllById_TagId(tagId);

        tagRepository.delete(tag);
    }

    // Поиск тега с проверкой принадлежности пользователю
    private Tag findTag(UUID userId, UUID tagId) {

        return tagRepository.findByIdAndUserId(tagId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Тег не найден")
                );
    }

    // Преобразование Entity в DTO
    private TagResponse mapToResponse(Tag tag) {

        TagResponse response = new TagResponse();

        response.setId(tag.getId());
        response.setName(tag.getName());
        response.setCreatedAt(tag.getCreatedAt());

        return response;
    }
}