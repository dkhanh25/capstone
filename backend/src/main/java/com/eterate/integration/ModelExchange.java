package com.eterate.integration;

import java.io.IOException;
import java.time.Duration;

@FunctionalInterface
public interface ModelExchange {

    ModelReply send(String body, Duration timeout) throws IOException, InterruptedException;
}
