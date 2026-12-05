package com.tempapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public class TelegramUpdateProcessor {

    private final TelegramBotClient telegramBotClient;
    private final TelegramLinkService telegramLinkService;

    public TelegramUpdateProcessor(
            TelegramBotClient telegramBotClient,
            TelegramLinkService telegramLinkService
    ) {
        this.telegramBotClient = telegramBotClient;
        this.telegramLinkService = telegramLinkService;
    }

    public void processUpdate(JsonNode update) {
        JsonNode message = update.path("message");

        if (message.isMissingNode()) {
            return;
        }

        long chatId = message.path("chat").path("id").asLong();
        long telegramUserId = message.path("from").path("id").asLong();

        String username = message.path("from").path("username").asText(null);
        String text = message.path("text").asText("");

        if (text.startsWith("/start")) {
            handleStart(text, telegramUserId, chatId, username);
            return;
        }

        if (text.startsWith("/help")) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Я бот TempApp. Чтобы привязать аккаунт, откройте ссылку подключения Telegram в приложении."
            );
            return;
        }

        telegramBotClient.sendMessage(
                chatId,
                "Я бот TempApp. Используйте /help, чтобы узнать, как подключить аккаунт."
        );
    }

    private void handleStart(
            String text,
            Long telegramUserId,
            Long chatId,
            String username
    ) {
        String[] parts = text.trim().split("\\s+", 2);

        if (parts.length < 2 || parts[1].isBlank()) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Привет! Для подключения Telegram откройте ссылку, созданную в вашем аккаунте TempApp."
            );
            return;
        }

        boolean linked = telegramLinkService.completeLink(
                parts[1],
                telegramUserId,
                chatId,
                username
        );

        if (linked) {
            telegramBotClient.sendMessage(
                    chatId,
                    "Ваш Telegram успешно подключён к TempApp!"
            );
        } else {
            telegramBotClient.sendMessage(
                    chatId,
                    "Не удалось подключить Telegram. Ссылка недействительна, устарела или уже использована. Создайте новую ссылку в TempApp."
            );
        }
    }
}