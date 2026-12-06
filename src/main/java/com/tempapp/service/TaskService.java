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

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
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

        String recurrenceRule = request.getRecurrenceRule();

        if (recurrenceRule != null) {
            recurrenceRule = recurrenceRule.toUpperCase(Locale.ROOT);
            task.setRecurrenceRule(recurrenceRule);
            task.setRecurrenceGroupId(UUID.randomUUID());
        }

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

        taskRepository.findByIdAndUserId(parentTaskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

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
        response.setRecurrenceGroupId(task.getRecurrenceGroupId());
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

        OffsetDateTime oldDueAt = task.getDueAt();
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

        String recurrenceRule = request.getRecurrenceRule();

        if (recurrenceRule != null) {
            recurrenceRule = recurrenceRule.toUpperCase(Locale.ROOT);

            task.setRecurrenceRule(recurrenceRule);

            if (task.getRecurrenceGroupId() == null) {
                task.setRecurrenceGroupId(UUID.randomUUID());
            }
        } else {
            task.setRecurrenceRule(null);
            task.setRecurrenceGroupId(null);
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());

            if (request.getStatus() == TaskStatus.COMPLETED) {
                if (task.getCompletedAt() == null) {
                    task.setCompletedAt(OffsetDateTime.now());
                }
            } else {
                task.setCompletedAt(null);
            }
        }

        Task updatedTask = taskRepository.save(task);

        if (oldStatus != TaskStatus.COMPLETED
                && updatedTask.getStatus() == TaskStatus.COMPLETED) {

            notificationService.createTaskCompletedNotification(updatedTask);

            createNextRecurringTask(updatedTask);
        }

        if (!Objects.equals(oldDueAt, updatedTask.getDueAt())) {
            notificationService.createTaskRescheduledNotification(updatedTask);
        }

        return mapToResponse(updatedTask);
    }


    @Transactional
    public TaskResponse completeTaskFromTelegram(UUID userId, UUID taskId) {

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found")
                );

        if (task.getStatus() != TaskStatus.COMPLETED) {
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(OffsetDateTime.now());

            Task completedTask = taskRepository.save(task);

            // Отдельное уведомление не создаём:
            // TelegramUpdateProcessor уже отправляет ответ пользователю.

            createNextRecurringTask(completedTask);

            return mapToResponse(completedTask);
        }

        return mapToResponse(task);
    }


    @Transactional
    public TaskResponse renameTaskFromTelegram(
            UUID userId,
            UUID taskId,
            String newTitle
    ) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }

        String title = newTitle.trim();

        if (title.length() > 255) {
            throw new IllegalArgumentException(
                    "Task title cannot exceed 255 characters"
            );
        }

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found")
                );

        task.setTitle(title);

        return mapToResponse(taskRepository.save(task));
    }

    private void createNextRecurringTask(Task completedTask) {

        String recurrenceRule = completedTask.getRecurrenceRule();

        if (recurrenceRule == null || recurrenceRule.isBlank()) {
            return;
        }

        OffsetDateTime currentDueAt = completedTask.getDueAt();

        if (currentDueAt == null) {
            return;
        }

        UUID recurrenceGroupId = completedTask.getRecurrenceGroupId();

        if (recurrenceGroupId == null) {
            recurrenceGroupId = UUID.randomUUID();
            completedTask.setRecurrenceGroupId(recurrenceGroupId);
        }

        OffsetDateTime nextDueAt;

        switch (recurrenceRule.toUpperCase(Locale.ROOT)) {
            case "DAILY" ->
                    nextDueAt = currentDueAt.plusDays(1);

            case "WEEKLY" ->
                    nextDueAt = currentDueAt.plusWeeks(1);

            case "MONTHLY" ->
                    nextDueAt = currentDueAt.plusMonths(1);

            default -> {
                return;
            }
        }

        boolean alreadyExists =
                taskRepository.existsByUserIdAndRecurrenceGroupIdAndDueAt(
                        completedTask.getUser().getId(),
                        recurrenceGroupId,
                        nextDueAt
                );

        if (alreadyExists) {
            return;
        }

        Task nextTask = new Task();

        nextTask.setUser(completedTask.getUser());
        nextTask.setTitle(completedTask.getTitle());
        nextTask.setDescription(completedTask.getDescription());
        nextTask.setStatus(TaskStatus.NEW);
        nextTask.setPriority(completedTask.getPriority());
        nextTask.setImportant(completedTask.isImportant());
        nextTask.setUrgent(completedTask.isUrgent());
        nextTask.setDueAt(nextDueAt);
        nextTask.setEstimatedDurationMinutes(
                completedTask.getEstimatedDurationMinutes()
        );
        nextTask.setRecurrenceRule(recurrenceRule.toUpperCase(Locale.ROOT));
        nextTask.setRecurrenceGroupId(recurrenceGroupId);

        Task savedNextTask = taskRepository.save(nextTask);

        notificationService.createNewTaskNotification(savedNextTask);
    }

    @Transactional
    public void deleteTask(UUID userId, UUID taskId) {

        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Задача не найдена")
                );

        taskRepository.delete(task);
    }
}
