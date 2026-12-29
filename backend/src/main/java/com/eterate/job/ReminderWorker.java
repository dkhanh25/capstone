package com.eterate.job;

import java.lang.reflect.InvocationTargetException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;

import com.eterate.common.dto.ClaimResult;
import com.eterate.common.dto.DeliveryClaim;
import com.eterate.common.enums.DeliveryAttemptOutcome;
import com.eterate.integration.EmailSender;
import com.eterate.service.ReminderDeliveryService;
import jakarta.mail.SendFailedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailParseException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderWorker {

    private final ReminderDeliveryService deliveries;
    private final EmailSender sender;

    public boolean processNext() {
        ClaimResult result = deliveries.claimNext();
        if (result.claim() != null) {
            deliver(result.claim());
        }
        return result.found();
    }

    private void deliver(DeliveryClaim claim) {
        Outcome outcome;
        try {
            sender.send(claim.message());
            outcome = new Outcome(DeliveryAttemptOutcome.SUBMITTED, false, null);
        }
        catch (RuntimeException ex) {
            outcome = classify(ex);
            log.warn("Reminder delivery {} attempt {} ended with {} ({})", claim.deliveryId(), claim.attemptNo(),
                    outcome.outcome(), ex.getClass().getSimpleName());
        }
        deliveries.recordOutcome(claim, outcome.outcome(), outcome.retryable(), outcome.failureCode());
    }

    static Outcome classify(Throwable failure) {
        if (failure instanceof MailPreparationException) {
            return new Outcome(DeliveryAttemptOutcome.FAILED, false, "preparation_failed");
        }
        if (failure instanceof MailParseException) {
            return new Outcome(DeliveryAttemptOutcome.FAILED, false, "parse_failed");
        }
        if (failure instanceof MailAuthenticationException) {
            return new Outcome(DeliveryAttemptOutcome.FAILED, false, "auth_failed");
        }
        boolean hasConnectFailure = false;
        SendFailedException sendFailed = null;
        for (Throwable current : flatten(failure)) {
            if (current instanceof SocketTimeoutException) {
                return new Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "timeout");
            }
            if (current instanceof ConnectException || current instanceof UnknownHostException
                    || current instanceof NoRouteToHostException
                    || current.getClass().getName().endsWith(".MailConnectException")) {
                hasConnectFailure = true;
            }
            if (sendFailed == null && current instanceof SendFailedException sfe) {
                sendFailed = sfe;
            }
        }
        if (hasConnectFailure) {
            return new Outcome(DeliveryAttemptOutcome.FAILED, true, "connect_failed");
        }
        if (sendFailed != null) {
            if (sendFailed.getValidSentAddresses() != null && sendFailed.getValidSentAddresses().length > 0) {
                return new Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "partial_send");
            }
            Integer code = smtpReturnCode(sendFailed);
            if (code != null && code >= 400 && code < 500) {
                return new Outcome(DeliveryAttemptOutcome.FAILED, true, "smtp_4xx");
            }
            if (code != null && code >= 500 && code < 600) {
                return new Outcome(DeliveryAttemptOutcome.FAILED, false, "smtp_5xx");
            }
            return new Outcome(DeliveryAttemptOutcome.FAILED, false, "send_rejected");
        }
        return new Outcome(DeliveryAttemptOutcome.UNKNOWN, false, "delivery_unknown");
    }

    private static Iterable<Throwable> flatten(Throwable root) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Throwable> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            Throwable current = stack.pop();
            if (current == null || !seen.add(current)) {
                continue;
            }
            if (current instanceof MailSendException mse) {
                for (Exception nested : mse.getMessageExceptions()) {
                    stack.push(nested);
                }
            }
            if (current.getCause() != null) {
                stack.push(current.getCause());
            }
        }
        return seen;
    }

    private static Integer smtpReturnCode(SendFailedException ex) {
        if (!ex.getClass().getName().endsWith(".SMTPSendFailedException")) {
            return null;
        }
        try {
            Object value = ex.getClass().getMethod("getReturnCode").invoke(ex);
            return value instanceof Integer code ? code : null;
        }
        catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            return null;
        }
    }

    record Outcome(DeliveryAttemptOutcome outcome, boolean retryable, String failureCode) {
    }
}
