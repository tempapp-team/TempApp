
package com.tempapp.service;

import com.tempapp.dto.LoginRequest;
import com.tempapp.dto.LoginResponse;
import com.tempapp.entity.RefreshToken;
import com.tempapp.entity.User;
import com.tempapp.repository.RefreshTokenRepository;
import com.tempapp.repository.UserRepository;
import com.tempapp.security.JwtService;
import com.tempapp.exception.InvalidCredentialsException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class LoginService {

    private static final int REFRESH_TOKEN_BYTES = 32;
    private static final int REFRESH_TOKEN_EXPIRATION_DAYS = 30;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    private final SecureRandom secureRandom = new SecureRandom();

    public LoginService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        // 1. Проверяем email и пароль
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (org.springframework.security.core.AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }

        // 2. Получаем пользователя из базы данных
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalStateException("Пользователь не найден")
                );

        // 3. Создаём access-токен
        String accessToken = jwtService.generateAccessToken(user.getId());

        // 4. Генерируем refresh-токен
        String refreshToken = generateRefreshToken();

        // 5. Сохраняем в базе только хеш токена
        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setTokenHash(hashToken(refreshToken));
        refreshTokenEntity.setExpiresAt(
                OffsetDateTime.now().plusDays(REFRESH_TOKEN_EXPIRATION_DAYS)
        );

        refreshTokenRepository.save(refreshTokenEntity);

        // 6. Возвращаем токены клиенту
        return new LoginResponse(
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpirationMs() / 1000
        );
    }


    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {

        // 1. Вычисляем хеш полученного токена
        String tokenHash = hashToken(rawRefreshToken);

        // 2. Ищем токен, который ещё не отозван
        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .orElseThrow(() ->
                        new InvalidCredentialsException()
                );

        // 3. Проверяем срок действия
        if (oldToken.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new InvalidCredentialsException();
        }

        // 4. Получаем пользователя
        User user = oldToken.getUser();

        // 5. Отзываем старый токен
        oldToken.setRevokedAt(OffsetDateTime.now());

        // 6. Создаём новый Access Token
        String accessToken = jwtService.generateAccessToken(user.getId());

        // 7. Генерируем новый Refresh Token
        String newRefreshToken = generateRefreshToken();

        // 8. Сохраняем новый токен в базе
        RefreshToken newToken = new RefreshToken();
        newToken.setUser(user);
        newToken.setTokenHash(hashToken(newRefreshToken));
        newToken.setExpiresAt(
                OffsetDateTime.now().plusDays(REFRESH_TOKEN_EXPIRATION_DAYS)
        );

        refreshTokenRepository.save(newToken);

        // 9. Возвращаем новую пару токенов
        return new LoginResponse(
                accessToken,
                newRefreshToken,
                jwtService.getAccessTokenExpirationMs() / 1000
        );
    }


    @Transactional
    public void logout(String rawRefreshToken) {

        // 1. Вычисляем хеш полученного токена
        String tokenHash = hashToken(rawRefreshToken);

        // 2. Ищем токен, который ещё не отозван
        refreshTokenRepository
                .findByTokenHashAndRevokedAtIsNull(tokenHash)
                .ifPresent(token -> {
                    // 3. Отзываем токен
                    token.setRevokedAt(OffsetDateTime.now());
                });
    }


    private String generateRefreshToken() {
        byte[] randomBytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Не удалось создать хеш токена",
                    exception
            );
        }
    }
}
