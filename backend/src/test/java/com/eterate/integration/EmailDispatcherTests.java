package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.eterate.common.dto.EmailMessage;
import com.eterate.support.IntegrationTest;
import com.eterate.support.TestInbox;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

@IntegrationTest
class EmailDispatcherTests {

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transactions;

    @Autowired
    TestInbox inbox;

    private final String recipient = UUID.randomUUID() + "@example.test";

    @Test
    void emailLeavesOnlyAfterTheCommit() throws Exception {
        transactions.executeWithoutResult(status -> {
            events.publishEvent(new EmailMessage(recipient, "a", "b", "c"));
            assertThat(deliveredCount()).isZero();
        });

        assertThat(deliveredCount()).isEqualTo(1);
    }

    @Test
    void rolledBackChangeSendsNothing() throws Exception {
        transactions.executeWithoutResult(status -> {
            events.publishEvent(new EmailMessage(recipient, "a", "b", "c"));
            status.setRollbackOnly();
        });

        assertThat(deliveredCount()).isZero();
    }

    private int deliveredCount() {
        try {
            return inbox.messagesTo(recipient).size();
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
