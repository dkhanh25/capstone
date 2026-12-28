package com.eterate.common.entity;

import com.eterate.common.dto.ConditionContent;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionCondition {

    @Column(nullable = false)
    private String ref;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String text;

    CriterionCondition(ConditionContent content) {
        this.ref = content.ref();
        this.title = content.title();
        this.text = content.text();
    }
}
