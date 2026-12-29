package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.response.ResumeResponse;

public interface ResumeService {

    ResumeResponse get(UUID ownerId, UUID goalId);
}
