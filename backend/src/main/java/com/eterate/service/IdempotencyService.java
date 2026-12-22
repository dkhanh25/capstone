package com.eterate.service;

import java.util.function.Supplier;

import com.eterate.common.dto.IdempotentRequest;

public interface IdempotencyService {

    <T> T execute(IdempotentRequest request, Class<T> responseType, Supplier<T> action);
}
