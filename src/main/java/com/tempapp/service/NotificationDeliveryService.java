
package com.tempapp.service;

import com.tempapp.entity.Notification;
import com.tempapp.entity.TelegramAccount;
import com.tempapp.repository.TelegramAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationDeliveryService {

    private final TelegramBotClient telegramBotClient;
    private final TelegramAccountRepository telegramAccountRepository;

    public NotificationDeliveryService(
            TelegramBotClient telegramBotClient,
            TelegramAccountRepository telegramAccountRepository
    ) {
        this.telegramBotClient = telegramBotClient;
        this.telegramAccountRepository = telegramAccountRepository;
    }

    public void send(Notification notification) {
        if (!telegramBotClient.isConfigured()) {
            throw new IllegalStateException(
                    "Telegram-бот не настроен"
            );
        }

        TelegramAccount account =
                telegramAccountRepository
                        .findByUserId(notification.getUser().getId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Telegram-аккаунт не привязан"
                                )
                        );

        String message = buildMessage(notification);

        telegramBotClient.sendMessage(
                account.getChatId(),
                message
        );
    }

    private String buildMessage(Notification notification) {
        return switch (notification.getType()) {
            case "NEW_TASK" ->
                    "📝 Создана новая задача: "
                            + notification.getTask().getTitle();

            case "TASK_COMPLETED" ->
                    "✅ Задача выполнена: "
                            + notification.getTask().getTitle();

            case "TASK_RESCHEDULED" ->
                    "📅 Изменён срок задачи: "
                            + notification.getTask().getTitle();

            case "DEADLINE_24H" ->
                    "⏰ До срока выполнения задачи остались сутки: "
                            + notification.getTask().getTitle();

            case "DEADLINE_1H" ->
                    "⏰ До срока выполнения задачи остался час: "
                            + notification.getTask().getTitle();

            case "DEADLINE_15M" ->
                    "⚠️ До срока выполнения задачи осталось 15 минут: "
                            + notification.getTask().getTitle();

            case "REST_REMINDER" ->
                    "☕ Время отдохнуть! Сделай небольшой перерыв.";

            case "NEW_EVENT" ->
                    "📅 Создано новое событие: "
                            + notification.getEvent().getTitle();

            case "EVENT_RESCHEDULED" ->
                    "📅 Изменено время события: "
                            + notification.getEvent().getTitle();

            default ->
                    "🔔 У тебя новое уведомление в TempApp.";
        };
    }
}
