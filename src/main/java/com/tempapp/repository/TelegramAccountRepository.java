
package com.tempapp.repository;

import com.tempapp.entity.TelegramAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TelegramAccountRepository
        extends JpaRepository<TelegramAccount, UUID> {

    Optional<TelegramAccount> findByUserId(UUID userId);

    Optional<TelegramAccount> findByTelegramUserId(Long telegramUserId);

    boolean existsByUserId(UUID userId);

    boolean existsByTelegramUserId(Long telegramUserId);

    void deleteByUserId(UUID userId);
}
