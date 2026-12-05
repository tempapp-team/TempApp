package com.tempapp.service;

import com.tempapp.dto.TaskCreateRequest;
import com.tempapp.dto.TaskResponse;
import com.tempapp.dto.TaskUpdateRequest;
import com.tempapp.entity.Task;
import com.tempapp.entity.User;
import com.tempapp.enums.TaskPriority;
import com.tempapp.enums.TaskStatus;
import com.tempapp.exception.ResourceNotFoundException;
import com.tempapp.repository.TaskRepository;
import com.tempapp.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public TaskResponse createTask(UUID userId, TaskCreateRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Пользователь не найден")
                );

        Task task = new Task();

        task.setUser(user);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());

        task.setStatus(TaskStatus.NEW);

        task.setPriority(
                request.getPriority() != null
                        ? request.getPriority()
                        : TaskPriority.MEDIUM
        );

        task.setImportant(request.isImportant());
        task.setUrgent(request.isUrgent());
        task.setDueAt(request.getDueAt());
        task.setEstimatedDurationMinutes(
                request.getEstimatedDurationMinutes()
        );
        task.setRecurrenceRule(request.getRecurrenceRule());

        if (request.getParentTaskId() != null) {
            Task parentTask = taskRepository
                    .findByIdAndUserId(request.getParentTaskId(), userId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Родительская задача не найдена"
                            )
                    );

            task.setParentTask(parentTask);
        }

        Task savedTask = taskRepository.save(task);

        // Создаём уведомление о новой задаче.
        notificationService.createNewTaskNotification(savedTask);

        return mapToResponse(savedTask);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(UUID userId) {

        return taskRepository.findAllByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<TaskResponse> getFilteredTasks(
            UUID userId,
            TaskStatus status,
            TaskPriority priority,
            String sortBy,
            String direction
    ) {
        List<Task> tasks;

        if (status != null && priority != null) {
            tasks = taskRepository.findAllByUserIdAndStatusAndPriority(
                    userId, status, priority
            );
        } else if (status != null) {
            tasks = taskRepository.findAllByUserIdAndStatus(userId, status);
        } else if (priority != null) {
            tasks = taskRepository.findAllByUserIdAndPriority(userId, priority);
        } else {
            tasks = taskRepository.findAllByUserId(userId);
        }

        java.util.Comparator<Task> comparator;

        switch (sortBy == null ? "createdAt" : sortBy) {
            case "dueAt" ->
                    comparator = java.util.Comparator.comparing(
                            Task::getDueAt,
                            java.util.Comparator.nullsLast(
                                    java.util.Comparator.naturalOrder()
                            )
                    );
            case "priority" ->
                    comparator = java.util.Comparator.comparing(
                            Task::getPriority
                    );
            case "createdAt" ->
                    comparator = java.util.Comparator.comparing(
                            Task::getCreatedAt
                    );
            default ->
                    throw new IllegalArgumentException(
                            "Недопустимое поле сортировки: " + sortBy
                    );
        }

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (direction != null && !"asc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException(
                    "Направление сортировки должно быть asc или desc"
            );
        }

        return tasks.stream()
                .sorted(comparator)
                .map(this::mapToResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID userId, UUID taskId) {

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        return mapToResponse(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getSubtasks(UUID userId, UUID parentTaskId) {

        // Проверяем, что родительская задача принадлежит текущему пользователю
        taskRepository.findByIdAndUserId(parentTaskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        // Получаем все подзадачи этой задачи
        return taskRepository.findAllByParentTaskId(parentTaskId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private TaskResponse mapToResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());

        response.setParentTaskId(
                task.getParentTask() != null
                        ? task.getParentTask().getId()
                        : null
        );

        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setImportant(task.isImportant());
        response.setUrgent(task.isUrgent());
        response.setDueAt(task.getDueAt());
        response.setEstimatedDurationMinutes(
                task.getEstimatedDurationMinutes()
        );
        response.setRecurrenceRule(task.getRecurrenceRule());
        response.setCompletedAt(task.getCompletedAt());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        return response;
    }

    @Transactional
    public TaskResponse updateTask(
            UUID userId,
            UUID taskId,
            TaskUpdateRequest request
    ) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        // Запоминаем прежние значения до обновления.
        java.time.OffsetDateTime oldDueAt = task.getDueAt();
        TaskStatus oldStatus = task.getStatus();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null
                ? request.getPriority()
                : TaskPriority.MEDIUM);
        task.setImportant(request.isImportant());
        task.setUrgent(request.isUrgent());
        task.setDueAt(request.getDueAt());
        task.setEstimatedDurationMinutes(
                request.getEstimatedDurationMinutes()
        );
        task.setRecurrenceRule(request.getRecurrenceRule());

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());

            if (request.getStatus() == TaskStatus.COMPLETED) {
                if (task.getCompletedAt() == null) {
                    task.setCompletedAt(java.time.OffsetDateTime.now());
                }
            } else {
                task.setCompletedAt(null);
            }
        }

        Task updatedTask = taskRepository.save(task);

        // Уведомление создаётся только при переходе в COMPLETED.
        if (oldStatus != TaskStatus.COMPLETED
                && updatedTask.getStatus() == TaskStatus.COMPLETED) {
            notificationService.createTaskCompletedNotification(updatedTask);
        }

        // Уведомление создаётся только при фактическом изменении срока.
        if (!java.util.Objects.equals(oldDueAt, updatedTask.getDueAt())) {
            notificationService.createTaskRescheduledNotification(updatedTask);
        }

        return mapToResponse(updatedTask);
    }


    public void deleteTask(UUID userId, UUID taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Задача не найдена"));

        taskRepository.delete(task);
    }
}