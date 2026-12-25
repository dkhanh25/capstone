package com.eterate.common.dto;

public record EmailMessage(String to, String subject, String text, String html) {

    @Override
    public String toString() {
        return "EmailMessage[subject=" + subject + "]";
    }
}
