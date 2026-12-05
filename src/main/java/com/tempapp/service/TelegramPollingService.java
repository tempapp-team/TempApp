package com.tempapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TelegramPollingService {

    private static final Logger log =
            LoggerFactory.getLogger(TelegramPollingService.class);

    private final TelegramBotClient telegramBotClient;
    private final TelegramUpdateProcessor updateProcessor;

    private Long offset;

    public TelegramPollingService(
            TelegramBotClient telegramBotClient,
            TelegramUpdateProcessor updateProcessor
    ) {
        this.telegramBotClient = telegramBotClient;
        this.updateProcessor = updateProcessor;
    }

    @Scheduled(fixedDelay = 1000)
    public void pollUpdates() {
        if (!telegramBotClient.isConfigured()) {
            return;
        }

        try {
            JsonNode response = telegramBotClient.getUpdates(offset);

            if (response == null || !response.path("ok").asBoolean()) {
                log.warn("Telegram returned an unsuccessful response");
                return;
            }

            JsonNode updates = response.path("result");

            if (!updates.isArray()) {
                return;
            }

            for (JsonNode update : updates) {
                long updateId = update.path("update_id").asLong();

                try {
                    updateProcessor.processUpdate(update);
                    offset = updateId + 1;
                } catch (Exception exception) {
                    log.warn(
                            "Failed to process Telegram update: {}",
                            exception.getClass().getSimpleName()
                    );
                    return;
                }
            }

        } catch (Exception exception) {
            log.warn(
                    "Telegram polling failed: {}",
                    exception.getClass().getSimpleName()
            );
        }
    }
}