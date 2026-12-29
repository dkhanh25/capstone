package com.eterate.mapper;

import com.eterate.common.dto.response.CheckpointResponse;
import com.eterate.common.dto.response.DeliveryResponse;
import com.eterate.common.dto.response.ReminderResponse;
import com.eterate.common.entity.Reminder;
import com.eterate.common.entity.ReminderDelivery;
import com.eterate.common.enums.CheckpointState;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ReminderMapper {

    ReminderResponse toResponse(Reminder reminder);

    @Mapping(target = "reminderId", source = "reminder.id")
    @Mapping(target = "state", source = "state")
    CheckpointResponse toCheckpointResponse(Reminder reminder, CheckpointState state);

    DeliveryResponse toDeliveryResponse(ReminderDelivery delivery);
}
