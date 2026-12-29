package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.CitableSegment;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.CriterionTask;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.dto.ExclusionBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.MappingDraft;
import com.eterate.common.dto.ModelResult;
import com.eterate.common.dto.PinnedMapping;
import com.eterate.common.dto.RunInput;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.dto.TextSegment;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunCriterion;
import com.eterate.common.entity.RunEvidence;
import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.SourceKind;
import com.eterate.common.enums.TaskKind;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.InferenceRunRepository;
import com.eterate.service.AssessmentService;
import com.eterate.service.JobService;
import com.eterate.service.MappingService;
import com.eterate.service.PinnedMappingService;
import com.eterate.service.RunExecutionService;
import com.eterate.service.RunFocusService;
import com.eterate.service.SuggestionService;
import com.eterate.util.NormalizedText;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RunExecutionServiceImpl implements RunExecutionService {

    private final InferenceRunRepository runs;
    private final GoalRevisionRepository goalRevisions;
    private final EvidenceRepository evidenceItems;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final CriterionVersionRepository criterionVersions;
    private final AssessmentService assessments;
    private final MappingService mappings;
    private final PinnedMappingService pinnedMappings;
    private final RunFocusService focuses;
    private final SuggestionService suggestions;
    private final JobService jobs;
    private final Clock clock;

    @Override
    public RunInput prepare(UUID runId) {
        InferenceRun run = runs.findById(runId).orElseThrow();
        if (run.getTaskKind() == TaskKind.PLAN) {
            return RunInput.of(focuses.describe(run));
        }
        GoalRevision goal = goalRevisions.findById(run.getGoalRevisionId()).orElseThrow();
        Map<String, CitableSegment> segments = new HashMap<>();
        List<EvidenceBrief> evidence = describeEvidence(run, segments);
        GoalBrief goalBrief = new GoalBrief(goal.getTitle(), goal.getSkillContext());
        List<PinnedMapping> pinned = pinnedMappings.findPinned(run);
        List<UUID> versionIds = run.getCriteria().stream().map(RunCriterion::getCriterionVersionId).toList();
        List<CriterionTask> tasks = criterionVersions.findVisibleByIds(versionIds, run.getOwnerId()).stream()
                .sorted(Comparator.comparing((CriterionVersion version) -> version.getCriterion().getCode(),
                        Comparator.nullsLast(Comparator.naturalOrder())).thenComparing(CriterionVersion::getId))
                .map(version -> new CriterionTask(version.getId(), new CriterionPrompt(describe(version), goalBrief,
                        evidence, describeExclusions(version, pinned, segments)), segments))
                .toList();
        return RunInput.of(run.getTaskKind(), tasks);
    }

    @Override
    @Transactional
    public void succeed(JobClaim claim, AssessmentDraft draft) {
        finish(claim, run -> {
            assessments.record(run, draft);
            run.succeed();
        });
    }

    @Override
    @Transactional
    public void succeed(JobClaim claim, MappingDraft draft) {
        finish(claim, run -> {
            mappings.record(run, draft);
            run.succeed();
        });
    }

    @Override
    @Transactional
    public void succeed(JobClaim claim, ModelResult<SuggestedStep> suggestion) {
        finish(claim, run -> {
            suggestions.record(run, suggestion);
            run.succeed();
        });
    }

    @Override
    @Transactional
    public void fail(JobClaim claim, RunReason reason) {
        finish(claim, run -> run.fail(reason));
    }

    @Override
    @Transactional
    public void expireOverdue() {
        Instant now = clock.instant();
        jobs.retireOverdue(now);
        runs.expireOverdue(now);
    }

    private void finish(JobClaim claim, Consumer<InferenceRun> outcome) {
        Optional<InferenceRun> run = jobs.finish(claim) ? runs.lockPending(claim.runId()) : Optional.empty();
        run.ifPresentOrElse(pending -> {
            outcome.accept(pending);
            log.info("Run {} finished as {} at claim {}", claim.runId(), pending.getState().getValue(),
                    claim.generation());
        }, () -> log.info("Run {} result of claim {} discarded", claim.runId(), claim.generation()));
    }

    private List<EvidenceBrief> describeEvidence(InferenceRun run, Map<String, CitableSegment> segments) {
        List<RunEvidence> pins = run.getEvidence().stream()
                .sorted(Comparator.comparing(RunEvidence::getEvidenceId)).toList();
        Map<UUID, SourceKind> kinds = evidenceItems.findAllById(pins.stream().map(RunEvidence::getEvidenceId).toList())
                .stream().collect(Collectors.toMap(Evidence::getId, Evidence::getSourceKind));
        Map<UUID, EvidenceRevision> revisions = evidenceRevisions
                .findAllById(pins.stream().map(RunEvidence::getEvidenceRevisionId).toList())
                .stream().collect(Collectors.toMap(EvidenceRevision::getId, Function.identity()));
        return pins.stream().map(pin -> describe(revisions.get(pin.getEvidenceRevisionId()),
                kinds.get(pin.getEvidenceId()), segments)).toList();
    }

    private EvidenceBrief describe(EvidenceRevision revision, SourceKind sourceKind,
            Map<String, CitableSegment> segments) {
        List<SegmentBrief> briefs = new ArrayList<>();
        for (TextSegment segment : new NormalizedText(revision.getText()).segments()) {
            String ref = "S" + (segments.size() + 1);
            segments.put(ref, new CitableSegment(revision.getId(), sourceKind, segment.start(), segment.end()));
            briefs.add(new SegmentBrief(ref, segment.text()));
        }
        return new EvidenceBrief(sourceKind, revision.getContribution(), briefs);
    }

    private List<ExclusionBrief> describeExclusions(CriterionVersion version, List<PinnedMapping> pinned,
            Map<String, CitableSegment> segments) {
        return version.getConditions().stream()
                .map(CriterionCondition::getRef)
                .map(ref -> new ExclusionBrief(ref, segments.entrySet().stream()
                        .filter(entry -> isExcluded(version.getId(), ref, entry.getValue(), pinned))
                        .sorted(Comparator.comparing(entry -> entry.getValue().start()))
                        .map(Map.Entry::getKey).toList()))
                .filter(exclusion -> !exclusion.segments().isEmpty()).toList();
    }

    private boolean isExcluded(UUID versionId, String conditionRef, CitableSegment segment,
            List<PinnedMapping> pinned) {
        List<PinnedMapping> links = pinned.stream().filter(link -> link.covers(versionId, conditionRef,
                segment.evidenceRevisionId(), segment.start(), segment.end())).toList();
        return links.stream().anyMatch(PinnedMapping::rejected)
                && links.stream().noneMatch(PinnedMapping::isReviewed);
    }

    private CriterionBrief describe(CriterionVersion version) {
        return new CriterionBrief(version.getTitle(), version.getGoalContext(), version.getConditions().stream()
                .map(condition -> new ConditionBrief(condition.getRef(), condition.getTitle(), condition.getText()))
                .toList(), version.getAcceptedEvidence(), version.getOptionalEnrichments(),
                version.getInferenceLimits(), version.getExamples());
    }
}
