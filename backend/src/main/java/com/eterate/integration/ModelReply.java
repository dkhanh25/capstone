package com.eterate.integration;

public record ModelReply(int status, String body) {

    @Override
    public String toString() {
        return "ModelReply[status=" + status + "]";
    }
}
