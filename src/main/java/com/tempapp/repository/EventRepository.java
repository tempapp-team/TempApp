
package com.tempapp.repository;

import com.tempapp.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    List<Event> findAllByUserId(UUID userId);

    Optional<Event> findByIdAndUserId(UUID id, UUID userId);

    List<Event> findAllByUserIdAndStartAtBetweenOrderByStartAtAsc(
            UUID userId,
            OffsetDateTime start,
            OffsetDateTime end
    );

    void deleteAllByUserId(UUID userId);
}
