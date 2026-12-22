package com.eterate.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ApiException;
import com.eterate.exception.InvalidInputException;
import com.eterate.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@IntegrationTest
class IdempotencyServiceTests {

    record Request(String title) {
    }

    record Response(UUID id, String note) {
    }

    @Autowired
    IdempotencyService idempotency;

    @Autowired
    TransactionTemplate transaction;

    private final UUID actor = UUID.randomUUID();
    private final AtomicInteger runs = new AtomicInteger();

    @Test
    void sameKeyAndBodyReplaysTheFirstResponse() {
        Response first = submit(actor, "a");

        assertThat(submit(actor, "a")).isEqualTo(first);
        assertThat(runs).hasValue(1);
    }

    @Test
    void sameKeyWithAnotherBodyConflicts() {
        submit(actor, "a");

        assertThatExceptionOfType(ApiException.class).isThrownBy(() -> submit(actor, "b"))
                .returns(ErrorCode.IDEMPOTENCY_CONFLICT, ApiException::getErrorCode);
        assertThat(runs).hasValue(1);
    }

    @Test
    void keysOfDifferentOwnersAreIndependent() {
        assertThat(submit(actor, "a")).isNotEqualTo(submit(UUID.randomUUID(), "a"));
    }

    @Test
    void rejectedWriteDoesNotUseUpTheKey() {
        assertThatExceptionOfType(ApiException.class).isThrownBy(() -> transaction.execute(status ->
                idempotency.execute(request(actor, "a"), Response.class, () -> {
                    throw new InvalidInputException(ErrorCode.INVALID_INPUT);
                })));

        assertThat(submit(actor, "a")).isNotNull();
    }

    @Test
    void simultaneousSubmitsStoreOneResult() throws Exception {
        int count = 8;
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Response>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(count)) {
            for (int i = 0; i < count; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return submit(actor, "a");
                }));
            }
            start.countDown();
        }
        Response expected = results.getFirst().get();
        for (Future<Response> result : results) {
            assertThat(result.get()).isEqualTo(expected);
        }
        assertThat(runs).hasValue(1);
    }

    @Test
    void callerMustOpenTheTransaction() {
        assertThatExceptionOfType(IllegalTransactionStateException.class).isThrownBy(() ->
                idempotency.execute(request(actor, "a"), Response.class, this::work));
    }

    private Response submit(UUID owner, String title) {
        return transaction.execute(status ->
                idempotency.execute(request(owner, title), Response.class, this::work));
    }

    private IdempotentRequest request(UUID owner, String title) {
        return new IdempotentRequest(owner, "test", "key", new Request(title));
    }

    private Response work() {
        runs.incrementAndGet();
        return new Response(UUID.randomUUID(), "đã lưu");
    }
}
