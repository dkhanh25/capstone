package com.eterate.support;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;

import com.eterate.common.dto.EmailMessage;
import com.eterate.config.EmailConfig;
import com.eterate.integration.EmailSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

@Primary
@Component
public class TestInbox implements EmailSender {

    private final List<EmailMessage> messages = new CopyOnWriteArrayList<>();
    private final Queue<RuntimeException> failures = new ConcurrentLinkedQueue<>();
    private final ThreadPoolTaskExecutor executor;

    TestInbox(@Qualifier(EmailConfig.EXECUTOR) ThreadPoolTaskExecutor executor) {
        this.executor = executor;
    }

    @Override
    public void send(EmailMessage message) {
        RuntimeException failure = failures.poll();
        if (failure != null) {
            throw failure;
        }
        messages.add(message);
    }

    public void failWith(RuntimeException... nextFailures) {
        failures.addAll(List.of(nextFailures));
    }

    public void clearFailures() {
        failures.clear();
    }

    public List<EmailMessage> messagesTo(String email) throws Exception {
        executor.submit(() -> { }).get();
        return messages.stream().filter(message -> message.to().equals(email)).toList();
    }
}
