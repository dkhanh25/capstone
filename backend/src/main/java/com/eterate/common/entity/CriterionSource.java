package com.eterate.common.entity;

import java.time.LocalDate;

import com.eterate.common.dto.SourceContent;
import com.eterate.common.enums.SourceClaim;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionSource {

    @Column(nullable = false)
    private String title;

    private String url;

    private String version;

    private LocalDate accessedOn;

    @Column(nullable = false)
    private String locator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceClaim claim;

    @Column(nullable = false)
    private String reuseStatus;

    CriterionSource(SourceContent content) {
        this.title = content.title();
        this.url = content.url();
        this.version = content.version();
        this.accessedOn = content.accessedOn() == null ? null : LocalDate.parse(content.accessedOn());
        this.locator = content.locator();
        this.claim = content.claim();
        this.reuseStatus = content.reuseStatus();
    }
}
