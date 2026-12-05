package com.tempapp.controller;

import com.tempapp.dto.TelegramAccountResponse;
import com.tempapp.dto.TelegramLinkResponse;
import com.tempapp.service.TelegramLinkService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/telegram")
public class TelegramController {

    private final TelegramLinkService telegramLinkService;

    public TelegramController(TelegramLinkService telegramLinkService) {
        this.telegramLinkService = telegramLinkService;
    }

    /**
     * Создать одноразовую ссылку для привязки Telegram.
     */
    @PostMapping("/link")
    public ResponseEntity<TelegramLinkResponse> createLink(
            Authentication authentication
    ) {
        TelegramLinkResponse response =
                telegramLinkService.createLink(authentication.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Получить состояние привязки Telegram.
     */
    @GetMapping("/account")
    public ResponseEntity<TelegramAccountResponse> getAccount(
            Authentication authentication
    ) {
        TelegramAccountResponse response =
                telegramLinkService.getAccount(authentication.getName());

        return ResponseEntity.ok(response);
    }

    /**
     * Отвязать Telegram от аккаунта TempApp.
     */
    @DeleteMapping("/account")
    public ResponseEntity<Void> unlinkAccount(
            Authentication authentication
    ) {
        telegramLinkService.unlinkAccount(authentication.getName());

        return ResponseEntity.noContent().build();
    }
}