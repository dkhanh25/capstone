package com.eterate.integration;

import java.time.Duration;
import java.util.Optional;

public record LanguageModels(LanguageModel primary, Optional<LanguageModel> backup, Duration backupAfter) {
}
