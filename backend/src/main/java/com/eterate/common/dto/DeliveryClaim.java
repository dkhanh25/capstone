package com.eterate.common.dto;

import java.util.UUID;

public record DeliveryClaim(UUID deliveryId, int generation, int attemptNo, EmailMessage message) {
}
