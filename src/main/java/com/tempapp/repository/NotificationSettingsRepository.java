
package com.tempapp.repository;

import com.tempapp.entity.NotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificationSettingsRepository
        extends JpaRepository<NotificationSettings, UUID> {

    Optional<NotificationSettings> findByUserId(UUID userId);

    Optional<NotificationSettings> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
