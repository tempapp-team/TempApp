package com.tempapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
public class TelegramBotClient {

    private final RestClient restClient;
    private final boolean configured;

    public TelegramBotClient(
            RestClient.Builder builder,
            @Value("${telegram.bot.token:}") String botToken
    ) {
        this.configured = botToken != null && !botToken.isBlank();

        if (configured) {
            // Настраиваем HTTP-прокси v2rayN
            HttpClient httpClient = HttpClient.newBuilder()
                    .proxy(ProxySelector.of(
                            new InetSocketAddress("127.0.0.1", 10809)
                    ))
                    .connectTimeout(Duration.ofSeconds(15))
                    .build();

            JdkClientHttpRequestFactory requestFactory =
                    new JdkClientHttpRequestFactory(httpClient);

            requestFactory.setReadTimeout(Duration.ofSeconds(30));

            this.restClient = builder
                    .requestFactory(requestFactory)
                    .baseUrl("https://api.telegram.org/bot" + botToken)
                    .build();
        } else {
            this.restClient = null;
        }
    }

    public boolean isConfigured() {
        return configured;
    }

    public JsonNode getUpdates(Long offset) {
        if (!configured) {
            throw new IllegalStateException(
                    "Telegram bot token is not configured"
            );
        }

        return restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder
                            .path("/getUpdates")
                            .queryParam("timeout", 20);

                    if (offset != null) {
                        uri.queryParam("offset", offset);
                    }

                    return uri.build();
                })
                .retrieve()
                .body(JsonNode.class);
    }

    public void sendMessage(Long chatId, String message) {
        if (!configured) {
            throw new IllegalStateException(
                    "Telegram bot token is not configured"
            );
        }

        Map<String, Object> request = new HashMap<>();
        request.put("chat_id", chatId);
        request.put("text", message);

        restClient.post()
                .uri("/sendMessage")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public JsonNode getMe() {
        if (!configured) {
            throw new IllegalStateException(
                    "Telegram bot token is not configured"
            );
        }

        return restClient.get()
                .uri("/getMe")
                .retrieve()
                .body(JsonNode.class);
    }
}