package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.entity.HistoryEvent;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface HistoryEventRepository extends Repository<HistoryEvent, UUID> {

    @Query("""
            select event from HistoryEvent event
            where event.ownerId = :ownerId and event.goalId = :goalId
              and (event.occurredAt < :occurredAt
                or (event.occurredAt = :occurredAt and event.eventId < :eventId))
            order by event.occurredAt desc, event.eventId desc""")
    List<HistoryEvent> findPageBefore(UUID ownerId, UUID goalId, Instant occurredAt, UUID eventId, Limit limit);
}
