package com.eterate.integration;

import java.time.Duration;
import java.util.Optional;

public record AssessmentModels(AssessmentModel primary, Optional<AssessmentModel> backup, Duration backupAfter) {
}
