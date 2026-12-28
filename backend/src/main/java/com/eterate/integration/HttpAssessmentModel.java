package com.eterate.integration;

import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
abstract class HttpAssessmentModel implements AssessmentModel {

    private static final Set<Integer> RETRYABLE = Set.of(408, 429, 500, 502, 503, 504, 529);

    protected final JsonMapper json = new JsonMapper();
    protected final AssessmentProtocol protocol;
    protected final ModelEndpoint endpoint;
    private final ModelExchange exchange;
    private final Semaphore slots;

    HttpAssessmentModel(ModelEndpoint endpoint, AssessmentProtocol protocol, ModelExchange exchange) {
        this.endpoint = endpoint;
        this.protocol = protocol;
        this.exchange = exchange;
        this.slots = new Semaphore(endpoint.maxConcurrent(), true);
    }

    protected abstract String request(AssessmentPrompt prompt);

    protected abstract String answerText(String body);

    @Override
    public String origin() {
        return endpoint.name();
    }

    @Override
    public AssessmentAnswer assess(AssessmentPrompt prompt, Duration timeout) {
        long started = System.nanoTime();
        try {
            if (!timeout.isPositive() || !slots.tryAcquire(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new ModelException(RunReason.TIMED_OUT, false);
            }
            try {
                return ask(prompt, timeout.minusNanos(System.nanoTime() - started));
            }
            finally {
                slots.release();
                log.info("Model {} returned after {} ms", origin(),
                        Duration.ofNanos(System.nanoTime() - started).toMillis());
            }
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new CancellationException();
        }
    }

    private AssessmentAnswer ask(AssessmentPrompt prompt, Duration timeout) throws InterruptedException {
        if (!timeout.isPositive()) {
            throw new ModelException(RunReason.TIMED_OUT, false);
        }
        try {
            ModelReply reply = exchange.send(request(prompt), timeout);
            if (reply.status() != 200) {
                log.warn("Model {} answered with status {}", origin(), reply.status());
                throw new ModelException(RunReason.PROVIDER_ERROR, RETRYABLE.contains(reply.status()));
            }
            return protocol.read(answerText(reply.body()));
        }
        catch (HttpTimeoutException ex) {
            throw new ModelException(RunReason.TIMED_OUT, false);
        }
        catch (IOException ex) {
            throw new ModelException(RunReason.PROVIDER_ERROR, true);
        }
        catch (JacksonException ex) {
            throw new InvalidAssessmentException("Invalid model response");
        }
    }
}
