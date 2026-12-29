package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Map;

import com.eterate.common.enums.DeliveryAttemptOutcome;
import jakarta.mail.Address;
import jakarta.mail.SendFailedException;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;

class ReminderWorkerTests {

    @Test
    void classifiesPermanentSpringMailExceptionsAsNonRetryableFailed() {
        assertThat(ReminderWorker.classify(new MailPreparationException("bad")))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, false, "preparation_failed"));
        assertThat(ReminderWorker.classify(new MailParseException("bad")))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, false, "parse_failed"));
        assertThat(ReminderWorker.classify(new MailAuthenticationException("bad")))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, false, "auth_failed"));
    }

    @Test
    void classifiesConnectAndDnsErrorsAsRetryableFailed() {
        assertThat(ReminderWorker.classify(new MailSendException("refused", new ConnectException("refused"))))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, true, "connect_failed"));
        assertThat(ReminderWorker.classify(new MailSendException("dns", new UnknownHostException("smtp"))))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, true, "connect_failed"));
    }

    @Test
    void classifiesTimeoutEvenInsideMessageExceptionsAsUnknown() {
        MailSendException wrapped = new MailSendException("send failed", null,
                Map.of("m1", new SocketTimeoutException("read timeout")));
        assertThat(ReminderWorker.classify(wrapped))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "timeout"));
    }

    @Test
    void classifiesPartialSendAsUnknownAndRejectedRecipientAsFailed() throws Exception {
        Address addr = new InternetAddress("a@example.test");
        SendFailedException partial = new SendFailedException("partial", null,
                new Address[] { addr }, new Address[] { addr }, new Address[0]);
        assertThat(ReminderWorker.classify(new MailSendException("partial", partial)))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "partial_send"));

        SendFailedException rejected = new SendFailedException("rejected", null,
                new Address[0], new Address[0], new Address[] { addr });
        assertThat(ReminderWorker.classify(new MailSendException("rejected", rejected)))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.FAILED, false, "send_rejected"));
    }

    @Test
    void classifiesUnexpectedRuntimeErrorAsUnknown() {
        assertThat(ReminderWorker.classify(new IllegalStateException("boom")))
                .isEqualTo(new ReminderWorker.Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "delivery_unknown"));
    }
}
