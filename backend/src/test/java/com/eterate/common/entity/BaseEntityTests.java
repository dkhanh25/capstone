package com.eterate.common.entity;

import java.time.Duration;
import java.time.Instant;

import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@IntegrationTest
class BaseEntityTests {

    @Autowired
    TestSampleRepository samples;

    @Autowired
    MutableClock clock;

    @BeforeEach
    void resetClock() {
        clock.reset();
    }

    @Test
    void identityAndTimesComeFromTheServer() {
        clock.advance(Duration.ofNanos(1_234_567));
        TestSample saved = create();
        TestSample found = samples.findById(saved.getId()).orElseThrow();

        assertThat(saved.getId().version()).isEqualTo(7);
        assertThat(found).isEqualTo(saved).hasSameHashCodeAs(saved);
        assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt())
                .isEqualTo(Instant.parse("2026-12-20T10:00:00.001234Z"));
    }

    @Test
    void updateMovesTimeAndVersion() {
        TestSample saved = create();
        clock.advance(Duration.ofMinutes(5));
        rename(saved, "b");
        TestSample found = samples.findById(saved.getId()).orElseThrow();

        assertThat(found.getVersion()).isEqualTo(saved.getVersion() + 1);
        assertThat(found.getUpdatedAt()).isEqualTo(saved.getUpdatedAt().plus(Duration.ofMinutes(5)));
        assertThat(found.getCreatedAt()).isEqualTo(saved.getCreatedAt());
    }

    @Test
    void secondWriterOfTheSameVersionFails() {
        TestSample stale = create();
        rename(stale, "first");
        stale.rename("second");

        assertThatExceptionOfType(OptimisticLockingFailureException.class)
                .isThrownBy(() -> samples.saveAndFlush(stale));
    }

    private TestSample create() {
        return samples.saveAndFlush(new TestSample("a"));
    }

    private void rename(TestSample sample, String name) {
        TestSample loaded = samples.findById(sample.getId()).orElseThrow();
        loaded.rename(name);
        samples.saveAndFlush(loaded);
    }
}
