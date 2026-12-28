package com.eterate.job;

import java.time.Duration;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.eterate.common.dto.AssessedCriterion;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.JobClaim;
import com.eterate.integration.AssessmentModel;
import com.eterate.integration.AssessmentModels;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CriterionAssessor {

    private final AssessmentModels models;
    private final ModelCaller caller;

    public AssessedCriterion assess(JobClaim claim, AssessmentTask task) {
        return models.backup().isEmpty()
                ? caller.call(models.primary(), claim, task)
                : assessWithBackup(claim, task, models.backup().get());
    }

    private AssessedCriterion assessWithBackup(JobClaim claim, AssessmentTask task, AssessmentModel backup) {
        ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();
        CompletionService<AssessedCriterion> answers = new ExecutorCompletionService<>(calls);
        try {
            answers.submit(() -> caller.call(models.primary(), claim, task));
            Future<AssessedCriterion> early = pollFor(answers, models.backupAfter());
            if (early != null && early.state() == Future.State.SUCCESS) {
                return early.resultNow();
            }
            answers.submit(() -> caller.call(backup, claim, task));
            Future<AssessedCriterion> next = answers.take();
            if (early == null && next.state() != Future.State.SUCCESS) {
                next = answers.take();
            }
            return resultOf(next);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new CancellationException();
        }
        finally {
            calls.shutdownNow();
        }
    }

    private Future<AssessedCriterion> pollFor(CompletionService<AssessedCriterion> answers, Duration wait)
            throws InterruptedException {
        return answers.poll(wait.toMillis(), TimeUnit.MILLISECONDS);
    }

    private AssessedCriterion resultOf(Future<AssessedCriterion> answer) throws InterruptedException {
        try {
            return answer.get();
        }
        catch (ExecutionException ex) {
            if (ex.getCause() instanceof RuntimeException) {
                throw (RuntimeException) ex.getCause();
            }
            throw new IllegalStateException(ex.getCause());
        }
    }
}
