
package com.tempapp.repository;

import com.tempapp.entity.TelegramLinkToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TelegramLinkTokenRepository
        extends JpaRepository<TelegramLinkToken, UUID> {

    Optional<TelegramLinkToken> findByTokenHash(String tokenHash);

    void deleteAllByUserId(UUID userId);

    void deleteAllByExpiresAtBefore(OffsetDateTime dateTime);
}
