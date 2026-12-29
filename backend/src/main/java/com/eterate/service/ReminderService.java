package com.eterate.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.eterate.common.dto.ReminderSnapshot;
import com.eterate.common.dto.request.SaveReminderRequest;
import com.eterate.common.dto.response.CheckpointResponse;
import com.eterate.common.dto.response.DeliveryResponse;
import com.eterate.common.dto.response.PageResponse;

public interface ReminderService {

    ReminderSnapshot get(UUID ownerId, UUID goalId);

    ReminderSnapshot save(UUID ownerId, UUID goalId, String ifMatch, SaveReminderRequest request);

    PageResponse<DeliveryResponse> listDeliveries(UUID ownerId, UUID reminderId, String cursor, int limit);

    PageResponse<CheckpointResponse> listCheckpoints(UUID ownerId, OffsetDateTime from, OffsetDateTime to,
            String cursor, int limit);
}
