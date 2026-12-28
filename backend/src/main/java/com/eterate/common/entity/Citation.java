package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.MappingStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Citation {

    @Column(nullable = false)
    private UUID runId;

    @Column(nullable = false)
    private UUID evidenceRevisionId;

    @Column(nullable = false)
    private int startOffset;

    @Column(nullable = false)
    private int endOffset;

    @Column(nullable = false)
    private String excerpt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MappingStatus mappingStatus;

    private UUID mappingDecisionId;
}
