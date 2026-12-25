package com.eterate.service;

import com.eterate.common.entity.InferenceRun;

public interface JobService {

    void enqueue(InferenceRun run);
}
