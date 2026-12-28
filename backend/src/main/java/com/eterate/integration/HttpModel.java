package com.eterate.integration;

import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.ModelException;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
abstract class HttpModel implements LanguageModel {

    private static final Set<Integer> RETRYABLE = Set.of(408, 429, 500, 502, 503, 504, 529);

    protected final JsonMapper json = new JsonMapper();
    protected final ModelEndpoint endpoint;
    private final ModelExchange exchange;
    private final Semaphore slots;

    HttpModel(ModelEndpoint endpoint, ModelExchange exchange) {
        this.endpoint = endpoint;
        this.exchange = exchange;
        this.slots = new Semaphore(endpoint.maxConcurrent(), true);
    }

    protected abstract String request(ModelProtocol<?> protocol, CriterionPrompt prompt);

    protected abstract String answerText(String body);

    @Override
    public String origin() {
        return endpoint.name();
    }

    @Override
    public <A> A ask(ModelProtocol<A> protocol, CriterionPrompt prompt, Duration timeout) {
        long started = System.nanoTime();
        try {
            if (!timeout.isPositive() || !slots.tryAcquire(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new ModelException(RunReason.TIMED_OUT, false);
            }
            try {
                return send(protocol, prompt, timeout.minusNanos(System.nanoTime() - started));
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

    private <A> A send(ModelProtocol<A> protocol, CriterionPrompt prompt, Duration timeout)
            throws InterruptedException {
        if (!timeout.isPositive()) {
            throw new ModelException(RunReason.TIMED_OUT, false);
        }
        try {
            ModelReply reply = exchange.send(request(protocol, prompt), timeout);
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
            throw new InvalidAnswerException("Invalid model response");
        }
    }
}
