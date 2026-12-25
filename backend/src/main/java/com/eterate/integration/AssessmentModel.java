package com.eterate.integration;

import java.time.Duration;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentPrompt;

public interface AssessmentModel {

    String origin();

    AssessmentAnswer assess(AssessmentPrompt prompt, Duration timeout);
}
