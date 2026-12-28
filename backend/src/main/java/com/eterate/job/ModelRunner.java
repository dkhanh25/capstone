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

import com.eterate.common.dto.CriterionTask;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.ModelResult;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.LanguageModels;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ModelRunner {

    private final LanguageModels models;
    private final ModelCaller caller;

    public <D> ModelResult<D> run(JobClaim claim, CriterionTask task, CriterionStep<D> step) {
        return models.backup().isEmpty()
                ? caller.call(models.primary(), claim, task, step)
                : runWithBackup(claim, task, step, models.backup().get());
    }

    private <D> ModelResult<D> runWithBackup(JobClaim claim, CriterionTask task, CriterionStep<D> step,
            LanguageModel backup) {
        ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();
        CompletionService<ModelResult<D>> answers = new ExecutorCompletionService<>(calls);
        try {
            answers.submit(() -> caller.call(models.primary(), claim, task, step));
            Future<ModelResult<D>> early = pollFor(answers, models.backupAfter());
            if (early != null && early.state() == Future.State.SUCCESS) {
                return early.resultNow();
            }
            answers.submit(() -> caller.call(backup, claim, task, step));
            Future<ModelResult<D>> next = answers.take();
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

    private <T> Future<T> pollFor(CompletionService<T> answers, Duration wait)
            throws InterruptedException {
        return answers.poll(wait.toMillis(), TimeUnit.MILLISECONDS);
    }

    private <T> T resultOf(Future<T> answer) throws InterruptedException {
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
