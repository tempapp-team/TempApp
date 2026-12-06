
package com.tempapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.tempapp.dto.TaskResponse;
import com.tempapp.entity.TelegramAccount;
import com.tempapp.enums.TaskStatus;
import com.tempapp.repository.TelegramAccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TelegramUpdateProcessor {

    private final TelegramBotClient telegramBotClient;
    private final TelegramLinkService telegramLinkService;
    private final TelegramAccountRepository telegramAccountRepository;
    private final TaskService taskService;

    public TelegramUpdateProcessor(
            TelegramBotClient telegramBotClient,
            TelegramLinkService telegramLinkService,
            TelegramAccountRepository telegramAccountRepository,
            TaskService taskService
    ) {
        this.telegramBotClient = telegramBotClient;
        this.telegramLinkService = telegramLinkService;
        this.telegramAccountRepository = telegramAccountRepository;
        this.taskService = taskService;
    }

    public void processUpdate(JsonNode update) {
        JsonNode message = update.path("message");

        if (message.isMissingNode()) {
            return;
        }

        long chatId = message.path("chat").path("id").asLong();
        long telegramUserId = message.path("from").path("id").asLong();

        String username = message.path("from").path("username").asText(null);
        String text = message.path("text").asText("").trim();

        if (text.isBlank()) {
            return;
        }

        if (text.startsWith("/start")) {
            handleStart(text, telegramUserId, chatId, username);
            return;
        }

        if (text.startsWith("/help")) {
            sendHelp(chatId);
            return;
        }

        TelegramAccount account = telegramAccountRepository
                .findByTelegramUserId(telegramUserId)
                .orElse(null);

        if (account == null) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Your Telegram account is not linked to TempApp. "
                            + "Please link it through the application first."
            );
            return;
        }

        UUID userId = account.getUser().getId();

        if (text.equals("/tasks")) {
            handleTasks(chatId, userId);
            return;
        }

        if (text.startsWith("/complete")) {
            handleComplete(text, chatId, userId);
            return;
        }

        if (text.startsWith("/edit")) {
            handleEdit(text, chatId, userId);
            return;
        }

        telegramBotClient.sendMessage(
                chatId,
                "Unknown command. Use /help to see available commands."
        );
    }

    private void handleStart(
            String text,
            Long telegramUserId,
            Long chatId,
            String username
    ) {
        String[] parts = text.split("\\s+", 2);

        if (parts.length < 2 || parts[1].isBlank()) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Hello! To link Telegram, open the connection link "
                            + "generated in your TempApp account."
            );
            return;
        }

        boolean linked = telegramLinkService.completeLink(
                parts[1].trim(),
                telegramUserId,
                chatId,
                username
        );

        if (linked) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Your Telegram account has been successfully linked to TempApp!"
            );
        } else {
            telegramBotClient.sendMessage(
                    chatId,
                    "Could not link Telegram. The link may be invalid, expired "
                            + "or already used. Generate a new link in TempApp."
            );
        }
    }

    private void sendHelp(Long chatId) {
        telegramBotClient.sendMessage(
                chatId,
                """
                TempApp bot commands:

                /help - show this help
                /tasks - show your active tasks
                /complete UUID - complete a task
                /edit UUID title New title - rename a task

                Example:
/complete 123e4567-e89b-12d3-a456-426614174000
                """
        );
    }

    private void handleTasks(Long chatId, UUID userId) {
        List<TaskResponse> tasks = taskService.getAllTasks(userId)
                .stream()
                .filter(task ->
                        task.getStatus() == TaskStatus.NEW
                                || task.getStatus() == TaskStatus.IN_PROGRESS
                )
                .limit(20)
                .toList();

        if (tasks.isEmpty()) {
            telegramBotClient.sendMessage(
                    chatId,
                    "You have no active tasks."
            );
            return;
        }

        StringBuilder message = new StringBuilder("Your active tasks:\n\n");

        for (TaskResponse task : tasks) {
            message.append("- ")
                    .append(task.getTitle())
                    .append("\nID: ")
                    .append(task.getId())
                    .append("\nStatus: ")
                    .append(task.getStatus())
                    .append("\n\n");
        }

        telegramBotClient.sendMessage(chatId, message.toString());
    }

    private void handleComplete(
            String text,
            Long chatId,
            UUID userId
    ) {
        String[] parts = text.split("\\s+");

        if (parts.length != 2) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Usage: /complete UUID"
            );
            return;
        }

        try {
            UUID taskId = UUID.fromString(parts[1]);

            TaskResponse task = taskService.completeTaskFromTelegram(
                    userId,
                    taskId
            );

            telegramBotClient.sendMessage(
                    chatId,
                    "Task completed: " + task.getTitle()
            );

        } catch (IllegalArgumentException exception) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Invalid task ID. Please provide a valid UUID."
            );
        } catch (Exception exception) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Could not complete the task. Check that the task exists "
                            + "and belongs to your account."
            );
        }
    }

    private void handleEdit(
            String text,
            Long chatId,
            UUID userId
    ) {
        String[] parts = text.split("\\s+", 4);

        if (parts.length != 4 || !parts[2].equalsIgnoreCase("title")) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Usage: /edit UUID title New title"
            );
            return;
        }

        try {
            UUID taskId = UUID.fromString(parts[1]);

            TaskResponse task = taskService.renameTaskFromTelegram(
                    userId,
                    taskId,
                    parts[3]
            );

            telegramBotClient.sendMessage(
                    chatId,
                    "Task renamed successfully: " + task.getTitle()
            );

        } catch (IllegalArgumentException exception) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Invalid task ID or title. Please check your command."
            );
        } catch (Exception exception) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Could not rename the task. Check that the task exists "
                            + "and belongs to your account."
            );
        }
    }
}
