package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.CreateReviewRequest;
import com.eterate.common.dto.response.ReviewResponse;

public interface ReviewService {

    ReviewResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateReviewRequest request);
}
