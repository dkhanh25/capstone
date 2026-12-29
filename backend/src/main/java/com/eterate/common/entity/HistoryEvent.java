package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.HistoryKind;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "goal_event")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistoryEvent {

    @Id
    private UUID eventId;

    private UUID ownerId;

    private UUID goalId;

    @Enumerated(EnumType.STRING)
    private HistoryKind kind;

    private Instant occurredAt;

    private UUID resourceId;

    private UUID planRevisionId;

    private UUID reviewId;

    private String detail;

    private Integer revisionNo;

    private String label;
}
