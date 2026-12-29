package com.eterate.common.dto;

public record ClaimResult(boolean found, DeliveryClaim claim) {

    public static final ClaimResult NONE = new ClaimResult(false, null);
    public static final ClaimResult SUPPRESSED = new ClaimResult(true, null);

    public static ClaimResult claimed(DeliveryClaim claim) {
        return new ClaimResult(true, claim);
    }
}
