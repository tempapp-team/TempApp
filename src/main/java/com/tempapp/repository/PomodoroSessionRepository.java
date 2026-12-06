package com.tempapp.repository;

import com.tempapp.entity.PomodoroSession;
import com.tempapp.enums.PomodoroStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PomodoroSessionRepository extends JpaRepository<PomodoroSession, UUID> {

    List<PomodoroSession> findAllByUserId(UUID userId);

    Optional<PomodoroSession> findByIdAndUserId(UUID id, UUID userId);

    List<PomodoroSession> findAllByUserIdAndStatus(
            UUID userId,
            PomodoroStatus status
    );

    List<PomodoroSession> findAllByUserIdAndStartedAtBetweenOrderByStartedAtDesc(
            UUID userId,
            OffsetDateTime start,
            OffsetDateTime end
    );

    List<PomodoroSession> findAllByTaskId(UUID taskId);

    boolean existsByUserIdAndStatus(
            UUID userId,
            PomodoroStatus status
    );

    List<PomodoroSession> findAllByUserIdAndStatusAndStartedAtGreaterThanEqualAndStartedAtLessThan(
            UUID userId,
            PomodoroStatus status,
            OffsetDateTime start,
            OffsetDateTime end
    );
}