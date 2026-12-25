package com.eterate.common.validation;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ObservedDateValidator implements ConstraintValidator<ObservedDate, String> {

    private static final int DATE_LENGTH = "yyyy-MM-dd".length();
    private static final ZoneOffset EARLIEST_ZONE = ZoneOffset.ofHours(14);

    private final Clock clock;

    @Override
    public boolean isValid(String text, ConstraintValidatorContext context) {
        if (text == null) {
            return true;
        }
        try {
            LocalDate latestToday = LocalDate.now(clock.withZone(EARLIEST_ZONE));
            return text.length() == DATE_LENGTH && !LocalDate.parse(text).isAfter(latestToday);
        }
        catch (DateTimeParseException ex) {
            return false;
        }
    }
}
