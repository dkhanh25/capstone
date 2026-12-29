package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.time.zone.ZoneRulesProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import com.eterate.common.dto.CheckpointPosition;
import com.eterate.common.dto.DeliveryPosition;
import com.eterate.common.dto.ReminderScheduled;
import com.eterate.common.dto.ReminderSnapshot;
import com.eterate.common.dto.request.SaveReminderRequest;
import com.eterate.common.dto.response.CheckpointResponse;
import com.eterate.common.dto.response.DeliveryResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Reminder;
import com.eterate.common.entity.ReminderDelivery;
import com.eterate.common.enums.CheckpointState;
import com.eterate.common.enums.DeliveryChannel;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.ReminderState;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.ReminderMapper;
import com.eterate.repository.ReminderDeliveryRepository;
import com.eterate.repository.ReminderRepository;
import com.eterate.service.ReminderService;
import com.eterate.util.CursorCodec;
import com.eterate.util.EntityTag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReminderServiceImpl implements ReminderService {

    private static final Pattern LOCAL_DUE_AT_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}$");
    private static final DateTimeFormatter LOCAL_DUE_AT_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final Set<String> ZONES = ZoneRulesProvider.getAvailableZoneIds();

    private final ReminderRepository reminders;
    private final ReminderDeliveryRepository deliveries;
    private final ReminderMapper mapper;
    private final CursorCodec cursors;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    @Override
    public ReminderSnapshot get(UUID ownerId, UUID goalId) {
        return snapshot(reminders.findByGoalIdAndOwnerId(goalId, ownerId).orElseThrow(NotFoundException::new));
    }

    @Override
    @Transactional
    public ReminderSnapshot save(UUID ownerId, UUID goalId, String ifMatch, SaveReminderRequest request) {
        Reminder reminder = reminders.findForUpdate(goalId, ownerId).orElseThrow(NotFoundException::new);
        EntityTag.requireMatch(ifMatch, tagOf(reminder));
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        Instant dueAt = validateAndResolveDueAt(request, now);
        reminder.update(request.localDueAt(), request.timezone(), request.emailOptIn(), request.state(), dueAt);
        reminders.flush();
        deliveries.suppressUnclaimedBeforeVersion(reminder.getId(), ownerId, reminder.getScheduleVersion(), now);
        if (request.state() == ReminderState.ENABLED && request.emailOptIn() && dueAt != null) {
            deliveries.save(new ReminderDelivery(ownerId, reminder.getId(), reminder.getScheduleVersion(), dueAt,
                    DeliveryChannel.EMAIL));
            events.publishEvent(new ReminderScheduled(dueAt));
        }
        return snapshot(reminder);
    }

    @Override
    public PageResponse<DeliveryResponse> listDeliveries(UUID ownerId, UUID reminderId, String cursor, int limit) {
        reminders.findByIdAndOwnerId(reminderId, ownerId).orElseThrow(NotFoundException::new);
        DeliveryPosition after = decodeCursor(cursor, DeliveryPosition.START, DeliveryPosition.class);
        List<ReminderDelivery> rows = deliveries.findPageAfter(ownerId, reminderId, after.dueAt(), after.id(),
                Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toDeliveryResponse,
                delivery -> cursors.encode(new DeliveryPosition(delivery.getDueAt(), delivery.getId())));
    }

    @Override
    public PageResponse<CheckpointResponse> listCheckpoints(UUID ownerId, OffsetDateTime from, OffsetDateTime to,
            String cursor, int limit) {
        Instant fromInstant = from.toInstant();
        Instant toInstant = to.toInstant();
        if (!fromInstant.isBefore(toInstant)) {
            throw new BadRequestException();
        }
        CheckpointPosition after = decodeCursor(cursor, CheckpointPosition.START, CheckpointPosition.class);
        Instant now = clock.instant();
        List<Reminder> rows = reminders.findCheckpoints(ownerId, fromInstant, toInstant, after.dueAt(),
                after.reminderId(), Limit.of(limit + 1));
        return PageResponse.of(rows, limit,
                reminder -> mapper.toCheckpointResponse(reminder,
                        reminder.getDueAt().isAfter(now) ? CheckpointState.UPCOMING : CheckpointState.DUE),
                reminder -> cursors.encode(new CheckpointPosition(reminder.getDueAt(), reminder.getId())));
    }

    private Instant validateAndResolveDueAt(SaveReminderRequest request, Instant now) {
        List<FieldProblem> problems = new ArrayList<>();
        ZoneId zone = validateZone(request.timezone(), problems);
        boolean enabled = request.state() == ReminderState.ENABLED;
        if (enabled && request.localDueAt() == null) {
            problems.add(new FieldProblem("#/localDueAt", "is required when enabled"));
        }
        if (enabled && request.timezone() == null) {
            problems.add(new FieldProblem("#/timezone", "is required when enabled"));
        }
        Instant dueAt = resolveLocalDueAt(request.localDueAt(), request.timezone(), zone, enabled, problems);
        if (enabled && dueAt != null && !dueAt.isAfter(now)) {
            problems.add(new FieldProblem("#/localDueAt", "must be in the future"));
        }
        if (!problems.isEmpty()) {
            throw new InvalidInputException(ErrorCode.INVALID_SCHEDULE, problems.toArray(FieldProblem[]::new));
        }
        return dueAt;
    }

    private ZoneId validateZone(String timezone, List<FieldProblem> problems) {
        if (timezone == null) {
            return null;
        }
        if (!ZONES.contains(timezone)) {
            problems.add(new FieldProblem("#/timezone", "must be a valid IANA time zone"));
            return null;
        }
        return ZoneId.of(timezone);
    }

    private Instant resolveLocalDueAt(String localDueAt, String timezone, ZoneId zone, boolean enabled,
            List<FieldProblem> problems) {
        if (localDueAt == null) {
            return null;
        }
        if (!LOCAL_DUE_AT_PATTERN.matcher(localDueAt).matches()) {
            problems.add(new FieldProblem("#/localDueAt", "must be a valid local date-time"));
            return null;
        }
        LocalDateTime local;
        try {
            local = LocalDateTime.parse(localDueAt, LOCAL_DUE_AT_FORMAT);
        }
        catch (DateTimeParseException ex) {
            problems.add(new FieldProblem("#/localDueAt", "must be a valid local date-time"));
            return null;
        }
        if (timezone == null) {
            if (!enabled) {
                problems.add(new FieldProblem("#/timezone", "is required when localDueAt is provided"));
            }
            return null;
        }
        if (zone == null) {
            return null;
        }
        if (zone.getRules().getValidOffsets(local).isEmpty()) {
            problems.add(new FieldProblem("#/localDueAt", "does not exist in the specified time zone"));
            return null;
        }
        return ZonedDateTime.of(local, zone).toInstant();
    }

    private <T> T decodeCursor(String cursor, T start, Class<T> type) {
        if (cursor == null) {
            return start;
        }
        if (cursor.isBlank()) {
            throw new BadRequestException();
        }
        return cursors.decode(cursor, type);
    }

    private ReminderSnapshot snapshot(Reminder reminder) {
        return new ReminderSnapshot(tagOf(reminder), mapper.toResponse(reminder));
    }

    private String tagOf(Reminder reminder) {
        return EntityTag.of(reminder.getId(), reminder.getScheduleVersion());
    }
}
