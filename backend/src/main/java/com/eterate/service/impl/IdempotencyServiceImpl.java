package com.eterate.service.impl;

import java.time.Clock;
import java.util.function.Supplier;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.entity.IdempotencyReceipt;
import com.eterate.common.entity.IdempotencyReceiptId;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ConflictException;
import com.eterate.repository.IdempotencyReceiptRepository;
import com.eterate.service.IdempotencyService;
import com.eterate.util.Sha256;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class IdempotencyServiceImpl implements IdempotencyService {

    private final IdempotencyReceiptRepository receipts;
    private final JsonMapper json;
    private final Clock clock;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public <T> T execute(IdempotentRequest request, Class<T> responseType, Supplier<T> action) {
        String requestHash = Sha256.hex(json.writeValueAsString(request.content()));
        boolean firstRequest = receipts.insertIfAbsent(request.actorId(), request.operation(),
                request.idempotencyKey(), requestHash, clock.instant()) == 1;
        if (!firstRequest) {
            return replay(findReceipt(request), requestHash, responseType);
        }
        T response = action.get();
        findReceipt(request).storeResponse(json.writeValueAsString(response));
        return response;
    }

    private IdempotencyReceipt findReceipt(IdempotentRequest request) {
        return receipts.findById(new IdempotencyReceiptId(request.actorId(), request.operation(),
                request.idempotencyKey())).orElseThrow();
    }

    private <T> T replay(IdempotencyReceipt receipt, String requestHash, Class<T> responseType) {
        if (!receipt.getRequestHash().equals(requestHash)) {
            throw new ConflictException(ErrorCode.IDEMPOTENCY_CONFLICT);
        }
        return json.readValue(receipt.getResponseBody(), responseType);
    }
}
