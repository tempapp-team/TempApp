
package com.tempapp.service;

import com.tempapp.dto.TelegramLinkResponse;
import com.tempapp.dto.TelegramAccountResponse;
import com.tempapp.entity.TelegramLinkToken;
import com.tempapp.entity.User;
import com.tempapp.entity.TelegramAccount;
import com.tempapp.repository.TelegramAccountRepository;
import com.tempapp.repository.TelegramLinkTokenRepository;
import com.tempapp.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class TelegramLinkService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final long TOKEN_LIFETIME_MINUTES = 10;

    private final TelegramLinkTokenRepository linkTokenRepository;
    private final TelegramAccountRepository telegramAccountRepository;
    private final UserRepository userRepository;
    private final String botUsername;

    public TelegramLinkService(
            TelegramLinkTokenRepository linkTokenRepository,
            TelegramAccountRepository telegramAccountRepository,
            UserRepository userRepository,
            @Value("${telegram.bot.username:}") String botUsername
    ) {
        this.linkTokenRepository = linkTokenRepository;
        this.telegramAccountRepository = telegramAccountRepository;
        this.userRepository = userRepository;
        this.botUsername = botUsername;
    }

    @Transactional
    public TelegramLinkResponse createLink(String email) {

        if (botUsername == null || botUsername.isBlank()) {
            throw new IllegalStateException(
                    "Не настроен username Telegram-бота"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException("Пользователь не найден")
                );

        if (telegramAccountRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException(
                    "К аккаунту уже привязан Telegram"
            );
        }

        // Удаляем предыдущие коды пользователя
        linkTokenRepository.deleteAllByUserId(user.getId());

        // Генерируем случайный одноразовый код
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Сохраняем только SHA-256 хеш кода
        String tokenHash = hashToken(token);

        OffsetDateTime expiresAt =
                OffsetDateTime.now().plusMinutes(TOKEN_LIFETIME_MINUTES);

        TelegramLinkToken linkToken = new TelegramLinkToken();
        linkToken.setUser(user);
        linkToken.setTokenHash(tokenHash);
        linkToken.setExpiresAt(expiresAt);

        linkTokenRepository.save(linkToken);

        // Формируем ссылку для Telegram
        String username = botUsername.replaceFirst("^@", "");

        String link = "https://t.me/" + username + "?start=" + token;

        return new TelegramLinkResponse(link, expiresAt);
    }

    @Transactional
    public boolean completeLink(
            String token,
            Long telegramUserId,
            Long chatId,
            String username
    ) {
        if (token == null || token.isBlank()
                || telegramUserId == null || chatId == null) {
            return false;
        }

        String tokenHash = hashToken(token);

        TelegramLinkToken linkToken = linkTokenRepository
                .findByTokenHash(tokenHash)
                .orElse(null);

        // Код не найден
        if (linkToken == null) {
            return false;
        }

        // Код истёк
        if (!linkToken.getExpiresAt().isAfter(OffsetDateTime.now())) {
            linkTokenRepository.delete(linkToken);
            return false;
        }

        User user = linkToken.getUser();

        // Telegram-аккаунт уже привязан к другому пользователю
        if (telegramAccountRepository.existsByTelegramUserId(telegramUserId)) {
            linkTokenRepository.delete(linkToken);
            return false;
        }

        // У пользователя уже есть привязанный Telegram
        if (telegramAccountRepository.existsByUserId(user.getId())) {
            linkTokenRepository.delete(linkToken);
            return false;
        }

        TelegramAccount account = new TelegramAccount();
        account.setUser(user);
        account.setTelegramUserId(telegramUserId);
        account.setChatId(chatId);
        account.setUsername(username);

        telegramAccountRepository.save(account);

        // Использованный код больше не должен действовать
        linkTokenRepository.delete(linkToken);

        return true;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Не удалось создать хеш кода",
                    exception
            );
        }
    }

    public TelegramAccountResponse getAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return telegramAccountRepository.findByUserId(user.getId())
                .map(account -> new TelegramAccountResponse(
                        true,
                        account.getUsername(),
                        account.getLinkedAt()
                ))
                .orElseGet(() -> new TelegramAccountResponse(
                        false,
                        null,
                        null
                ));
    }

    @Transactional
    public void unlinkAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        telegramAccountRepository.deleteByUserId(user.getId());
        linkTokenRepository.deleteAllByUserId(user.getId());
    }
}
