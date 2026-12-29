package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.ReminderDeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderDeliveryAttemptRepository extends JpaRepository<ReminderDeliveryAttempt, UUID> {
}
