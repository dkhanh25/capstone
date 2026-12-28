package com.eterate.support;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.eterate.common.dto.CitableSegment;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.CriterionTask;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.enums.SourceKind;

public final class TestTasks {

    private TestTasks() {
    }

    public static CriterionTask task() {
        UUID revision = UUID.randomUUID();
        CriterionBrief criterion = new CriterionBrief("Giải thích ca kiểm thử", null, List.of(
                new ConditionBrief("R1", "Hành vi", "Nêu hành vi."), new ConditionBrief("R2", "Lỗi", "Nêu lỗi."),
                new ConditionBrief("R3", "Giới hạn", "Nêu giới hạn.")), null, List.of(), null, List.of());
        List<EvidenceBrief> evidence = List.of(
                new EvidenceBrief(SourceKind.REPORTED_OPINION, null, List.of(new SegmentBrief("S1", "Bạn ấy giỏi."))),
                new EvidenceBrief(SourceKind.PRACTICE, "Tự viết", List.of(new SegmentBrief("S2", "Gửi 0."),
                        new SegmentBrief("S3", "Từ chối."))));
        return new CriterionTask(UUID.randomUUID(),
                new CriterionPrompt(criterion, new GoalBrief("Kiểm thử", null), evidence, List.of()),
                Map.of("S1", new CitableSegment(UUID.randomUUID(), SourceKind.REPORTED_OPINION, 0, 12),
                        "S2", new CitableSegment(revision, SourceKind.PRACTICE, 0, 6),
                        "S3", new CitableSegment(revision, SourceKind.PRACTICE, 7, 15)));
    }

    public static JobClaim claimUntil(Instant deadline) {
        return new JobClaim(UUID.randomUUID(), UUID.randomUUID(), 1, deadline, UUID.randomUUID());
    }
}
