package com.eterate.common.entity;

import java.util.UUID;

import jakarta.persistence.Embeddable;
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
public class Association {

    private UUID criterionVersionId;

    private String conditionRef;

    private UUID evidenceRevisionId;

    private Integer startOffset;

    private Integer endOffset;

    private String excerpt;
}
