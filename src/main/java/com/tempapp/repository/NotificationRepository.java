
package com.tempapp.repository;

import com.tempapp.entity.Notification;
import com.tempapp.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    List<Notification> findAllByUserId(UUID userId);

    Optional<Notification> findByIdAndUserId(UUID id, UUID userId);

    List<Notification> findAllByUserIdAndStatus(
            UUID userId,
            NotificationStatus status
    );

    List<Notification> findAllByStatusAndScheduledAtLessThanEqual(
            NotificationStatus status,
            OffsetDateTime scheduledAt
    );

    List<Notification> findAllByUserIdOrderByScheduledAtDesc(UUID userId);

    List<Notification> findAllByUserIdAndTypeAndStatus(
            UUID userId,
            String type,
            NotificationStatus status
    );

    void deleteAllByUserId(UUID userId);

    boolean existsByTaskIdAndTypeAndScheduledAt(
            UUID taskId,
            String type,
            OffsetDateTime scheduledAt
    );

    Optional<Notification> findByUserIdAndTypeAndStatusAndScheduledAt(
            UUID userId,
            String type,
            NotificationStatus status,
            OffsetDateTime scheduledAt
    );

    long countByUserIdAndStatusAndSentAtGreaterThanEqualAndSentAtLessThan(
            UUID userId,
            NotificationStatus status,
            OffsetDateTime start,
            OffsetDateTime end
    );
}
