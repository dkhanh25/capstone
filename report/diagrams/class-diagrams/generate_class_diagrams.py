#!/usr/bin/env python3
"""Deterministic pure black-and-white UML Class Diagram generator (SVG -> vector PDF)."""
from dataclasses import dataclass, field
from html import escape
import os
from typing import List, Tuple
import pymupdf

FONT_FAMILY = "Liberation Sans, Arial, Helvetica, sans-serif"
TITLE_SIZE = 18
NAME_SIZE = 13.5
ITEM_SIZE = 11.0
MULT_SIZE = 11.0
LINE_H = 16.0
PAD_X = 11.0
PAD_Y = 8.0
HEADER_H = 30.0
DIAMOND_LEN = 16.0
DIAMOND_HALF = 5.5
TRI_LEN = 13.0
TRI_HALF = 7.0


@dataclass
class UmlClass:
    key: str
    name: str
    attrs: List[str]
    methods: List[str]
    x: float
    y: float
    w: float
    abstract: bool = False
    _h: float = field(init=False)

    def __post_init__(self) -> None:
        attr_h = max(1, len(self.attrs)) * LINE_H + PAD_Y * 2
        meth_h = max(1, len(self.methods)) * LINE_H + PAD_Y * 2
        self._h = HEADER_H + attr_h + meth_h

    @property
    def h(self) -> float:
        return self._h

    @property
    def right(self) -> float:
        return self.x + self.w

    @property
    def bottom(self) -> float:
        return self.y + self.h

    @property
    def cx(self) -> float:
        return self.x + self.w / 2.0

    @property
    def cy(self) -> float:
        return self.y + self.h / 2.0


def class_svg(c: UmlClass) -> str:
    attr_h = max(1, len(c.attrs)) * LINE_H + PAD_Y * 2
    y_attr_top = c.y + HEADER_H
    y_meth_top = y_attr_top + attr_h
    style_italic = ' font-style="italic"' if c.abstract else ""
    parts = [
        f'<rect x="{c.x:.1f}" y="{c.y:.1f}" width="{c.w:.1f}" height="{c.h:.1f}" fill="#FFFFFF" stroke="#000000" stroke-width="1.3"/>',
        f'<line x1="{c.x:.1f}" y1="{y_attr_top:.1f}" x2="{c.right:.1f}" y2="{y_attr_top:.1f}" stroke="#000000" stroke-width="1.1"/>',
        f'<line x1="{c.x:.1f}" y1="{y_meth_top:.1f}" x2="{c.right:.1f}" y2="{y_meth_top:.1f}" stroke="#000000" stroke-width="1.1"/>',
        f'<text x="{c.cx:.1f}" y="{c.y + 20.0:.1f}" text-anchor="middle" font-family="{FONT_FAMILY}" font-size="{NAME_SIZE}" font-weight="bold"{style_italic} fill="#000000">{escape(c.name)}</text>',
    ]
    for i, a in enumerate(c.attrs):
        ty = y_attr_top + PAD_Y + (i + 0.78) * LINE_H
        parts.append(
            f'<text x="{c.x + PAD_X:.1f}" y="{ty:.1f}" font-family="{FONT_FAMILY}" font-size="{ITEM_SIZE}" fill="#000000">{escape(a)}</text>'
        )
    for i, m in enumerate(c.methods):
        ty = y_meth_top + PAD_Y + (i + 0.78) * LINE_H
        parts.append(
            f'<text x="{c.x + PAD_X:.1f}" y="{ty:.1f}" font-family="{FONT_FAMILY}" font-size="{ITEM_SIZE}" fill="#000000">{escape(m)}</text>'
        )
    return "\n".join(parts)


def polyline_svg(pts: List[Tuple[float, float]]) -> str:
    p_str = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
    return f'<polyline points="{p_str}" fill="none" stroke="#000000" stroke-width="1.2" stroke-linejoin="miter"/>'


def diamond_svg(anchor: Tuple[float, float], direction: str, filled: bool) -> str:
    """Draw a diamond whose outer tip touches anchor; extends along direction ('up','down','left','right')."""
    ax, ay = anchor
    fill = "#000000" if filled else "#FFFFFF"
    if direction == "down":
        pts = [(ax, ay), (ax + DIAMOND_HALF, ay + DIAMOND_LEN / 2), (ax, ay + DIAMOND_LEN), (ax - DIAMOND_HALF, ay + DIAMOND_LEN / 2)]
    elif direction == "up":
        pts = [(ax, ay), (ax + DIAMOND_HALF, ay - DIAMOND_LEN / 2), (ax, ay - DIAMOND_LEN), (ax - DIAMOND_HALF, ay - DIAMOND_LEN / 2)]
    elif direction == "right":
        pts = [(ax, ay), (ax + DIAMOND_LEN / 2, ay - DIAMOND_HALF), (ax + DIAMOND_LEN, ay), (ax + DIAMOND_LEN / 2, ay + DIAMOND_HALF)]
    elif direction == "left":
        pts = [(ax, ay), (ax - DIAMOND_LEN / 2, ay - DIAMOND_HALF), (ax - DIAMOND_LEN, ay), (ax - DIAMOND_LEN / 2, ay + DIAMOND_HALF)]
    else:
        raise ValueError(direction)
    p_str = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
    return f'<polygon points="{p_str}" fill="{fill}" stroke="#000000" stroke-width="1.2"/>'


def triangle_up_svg(tip: Tuple[float, float]) -> str:
    """Hollow UML generalization triangle pointing UP into superclass bottom border."""
    tx, ty = tip
    pts = [(tx, ty), (tx - TRI_HALF, ty + TRI_LEN), (tx + TRI_HALF, ty + TRI_LEN)]
    p_str = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
    return f'<polygon points="{p_str}" fill="#FFFFFF" stroke="#000000" stroke-width="1.25"/>'


def mult_svg(x: float, y: float, text: str, anchor: str = "middle") -> str:
    return (
        f'<text x="{x:.1f}" y="{y:.1f}" text-anchor="{anchor}" '
        f'font-family="{FONT_FAMILY}" font-size="{MULT_SIZE}" fill="#000000">{escape(text)}</text>'
    )


def estimate_max_text_w(c: UmlClass) -> float:
    all_lines = c.attrs + c.methods
    max_len = max((len(s) for s in all_lines), default=0)
    # Conservative width estimate for 11px sans-serif proportional font (~6.1px/char avg)
    return max(len(c.name) * 8.4 + 24, max_len * 6.05 + PAD_X * 2)


def validate_classes(title: str, classes: List[UmlClass]) -> None:
    for c in classes:
        est = estimate_max_text_w(c)
        if est > c.w:
            print(f"WARN [{title}] {c.name}: est text width {est:.1f} > box w {c.w:.1f}")
    for i in range(len(classes)):
        for j in range(i + 1, len(classes)):
            a, b = classes[i], classes[j]
            if not (a.right + 12 < b.x or b.right + 12 < a.x or a.bottom + 12 < b.y or b.bottom + 12 < a.y):
                raise RuntimeError(f"BOX OVERLAP in {title}: {a.name} and {b.name}")


def build_svg(title: str, w: float, h: float, classes: List[UmlClass], edges: List[str]) -> str:
    validate_classes(title, classes)
    body = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{w:.0f}" height="{h:.0f}" viewBox="0 0 {w:.0f} {h:.0f}">',
        f'<rect x="0" y="0" width="{w:.0f}" height="{h:.0f}" fill="#FFFFFF"/>',
        f'<text x="{w / 2:.1f}" y="30" text-anchor="middle" font-family="{FONT_FAMILY}" font-size="{TITLE_SIZE}" font-weight="bold" fill="#000000">{escape(title)}</text>',
        '<g id="edges">',
        *edges,
        "</g>",
        '<g id="classes">',
        *(class_svg(c) for c in classes),
        "</g>",
        "</svg>",
    ]
    return "\n".join(body)


def make_cd01() -> Tuple[str, float, float]:
    """CD01: Account, Goal, Catalog and Evidence (12 classes)."""
    W, H = 1160.0, 1140.0

    # Row 1: Abstract parents centered over their two subclasses
    account = UmlClass(
        "Account", "Account",
        ["- accountId: UUID", "- email: String", "- state: String", "- createdAt: Instant"],
        ["+ authenticate(): Session", "+ requestRecovery(): void", "+ revokeSession(): void"],
        x=165, y=58, w=234, abstract=True,
    )
    criterion = UmlClass(
        "Criterion", "Criterion",
        ["- criterionId: UUID", "- code: String", "- title: String", "- scope: String"],
        ["+ createVersion(): CriterionVersion", "+ getActiveVersion(): CriterionVersion"],
        x=705, y=58, w=258, abstract=True,
    )

    # Row 2: Concrete subclasses (y = 266)
    learner = UmlClass(
        "Learner", "Learner",
        ["- timezone: String", "- availability: String"],
        ["+ createGoal(): Goal", "+ submitEvidence(): Evidence", "+ requestExport(): DataExport", "+ requestDeletion(): DeletionMarker"],
        x=32, y=266, w=250,
    )
    operator = UmlClass(
        "CatalogOperator", "CatalogOperator",
        ["- operatorRole: String", "- assignedDomain: String"],
        ["+ draftCriterion(): CriterionVersion", "+ reviewVersion(): void", "+ publishVersion(): void", "+ retireVersion(): void"],
        x=316, y=266, w=248,
    )
    shared = UmlClass(
        "SharedCriterion", "SharedCriterion",
        ["- domainTag: String", "- sourceRefs: String[*]"],
        ["+ submitForReview(): void", "+ publish(): void"],
        x=612, y=266, w=206,
    )
    personal = UmlClass(
        "PersonalCriterion", "PersonalCriterion",
        ["- ownerId: UUID", "- customNotes: String"],
        ["+ editConditions(): void", "+ archive(): void"],
        x=854, y=266, w=196,
    )

    # Row 3: Evidence & Goal (y = 506)
    evidence = UmlClass(
        "Evidence", "Evidence",
        ["- evidenceId: UUID", "- sourceKind: String", "- currentRevisionId: UUID"],
        ["+ addRevision(): EvidenceRevision", "+ getLatestRevision(): EvidenceRevision", "+ markRedacted(): void"],
        x=32, y=506, w=262,
    )
    goal = UmlClass(
        "Goal", "Goal",
        ["- goalId: UUID", "- title: String", "- state: String", "- currentRevisionId: UUID"],
        ["+ updateContext(): GoalRevision", "+ pause(): void", "+ resume(): void", "+ close(): void"],
        x=326, y=506, w=234,
    )

    # Row 4: Revisions & CriterionVersion (y = 762)
    ev_rev = UmlClass(
        "EvidenceRevision", "EvidenceRevision",
        ["- revisionId: UUID", "- revisionNo: int", "- text: String", "- contribution: String", "- observedAt: Instant"],
        ["+ extractSpans(): List", "+ resolveExcerpt(): String"],
        x=32, y=762, w=232,
    )
    goal_rev = UmlClass(
        "GoalRevision", "GoalRevision",
        ["- revisionId: UUID", "- revisionNo: int", "- skillContext: String", "- availability: String", "- createdAt: Instant"],
        ["+ selectCriteria(): void", "+ getPinnedCriteria(): List"],
        x=326, y=762, w=228,
    )
    crit_ver = UmlClass(
        "CriterionVersion", "CriterionVersion",
        ["- versionId: UUID", "- versionNo: int", "- status: String", "- conditions: String[*]"],
        ["+ validateRubric(): boolean", "+ retire(): void"],
        x=672, y=762, w=234,
    )

    # Row 5: EvidenceSpan (y = 1000)
    ev_span = UmlClass(
        "EvidenceSpan", "EvidenceSpan",
        ["- segmentId: String", "- startCp: int", "- endCp: int"],
        ["+ validateBounds(): boolean"],
        x=32, y=1000, w=214,
    )

    classes = [account, criterion, learner, operator, shared, personal, evidence, goal, ev_rev, goal_rev, crit_ver, ev_span]

    edges = []
    # 1. Generalization: Account <|-- Learner, CatalogOperator (shared bus)
    bus_acc_y = 232.0
    acc_tip = (account.cx, account.bottom)
    edges.append(polyline_svg([(learner.cx, learner.y), (learner.cx, bus_acc_y), (operator.cx, bus_acc_y), (operator.cx, operator.y)]))
    edges.append(polyline_svg([(account.cx, bus_acc_y), (account.cx, account.bottom + TRI_LEN)]))
    edges.append(triangle_up_svg(acc_tip))

    # 2. Generalization: Criterion <|-- SharedCriterion, PersonalCriterion (shared bus)
    bus_crit_y = 232.0
    crit_tip = (criterion.cx, criterion.bottom)
    edges.append(polyline_svg([(shared.cx, shared.y), (shared.cx, bus_crit_y), (personal.cx, bus_crit_y), (personal.cx, personal.y)]))
    edges.append(polyline_svg([(criterion.cx, bus_crit_y), (criterion.cx, criterion.bottom + TRI_LEN)]))
    edges.append(triangle_up_svg(crit_tip))

    # 3. Association: CatalogOperator "*" -- "*" SharedCriterion (horizontal)
    op_sh_y = 338.0
    edges.append(polyline_svg([(operator.right, op_sh_y), (shared.x, op_sh_y)]))
    edges.append(mult_svg(operator.right + 12, op_sh_y - 7, "*", "middle"))
    edges.append(mult_svg(shared.x - 12, op_sh_y - 7, "*", "middle"))

    # 4. Aggregation: Learner "1" o-- "*" Evidence (straight down, port x=96)
    p_ev_x = 96.0
    edges.append(polyline_svg([(p_ev_x, learner.bottom + DIAMOND_LEN), (p_ev_x, evidence.y)]))
    edges.append(diamond_svg((p_ev_x, learner.bottom), "down", filled=False))
    edges.append(mult_svg(p_ev_x - 12, learner.bottom + 19, "1", "end"))
    edges.append(mult_svg(p_ev_x - 12, evidence.y - 8, "*", "end"))

    # 5. Aggregation: Learner "1" o-- "*" Goal (port x=190 -> Goal x=362, corridor y=462)
    p_goal_x = 190.0
    goal_top_x = 376.0
    edges.append(polyline_svg([(p_goal_x, learner.bottom + DIAMOND_LEN), (p_goal_x, 468.0), (goal_top_x, 468.0), (goal_top_x, goal.y)]))
    edges.append(diamond_svg((p_goal_x, learner.bottom), "down", filled=False))
    edges.append(mult_svg(p_goal_x - 11, learner.bottom + 19, "1", "end"))
    edges.append(mult_svg(goal_top_x + 12, goal.y - 8, "*", "start"))

    # 6. Aggregation: Learner "1" o-- "*" PersonalCriterion (port x=254 -> corridor y=444 -> PersonalCriterion bottom x=952)
    p_pc_x = 254.0
    pc_bot_x = 952.0
    edges.append(polyline_svg([(p_pc_x, learner.bottom + DIAMOND_LEN), (p_pc_x, 444.0), (pc_bot_x, 444.0), (pc_bot_x, personal.bottom)]))
    edges.append(diamond_svg((p_pc_x, learner.bottom), "down", filled=False))
    edges.append(mult_svg(p_pc_x + 11, learner.bottom + 19, "1", "start"))
    edges.append(mult_svg(pc_bot_x + 12, personal.bottom + 17, "*", "start"))

    # 7. Composition: Evidence "1" *-- "1..*" EvidenceRevision (straight down)
    er_x = ev_rev.cx
    edges.append(polyline_svg([(er_x, evidence.bottom + DIAMOND_LEN), (er_x, ev_rev.y)]))
    edges.append(diamond_svg((er_x, evidence.bottom), "down", filled=True))
    edges.append(mult_svg(er_x + 12, evidence.bottom + 19, "1", "start"))
    edges.append(mult_svg(er_x + 12, ev_rev.y - 8, "1..*", "start"))

    # 8. Composition: EvidenceRevision "1" *-- "*" EvidenceSpan (straight down)
    es_x = ev_span.cx
    edges.append(polyline_svg([(es_x, ev_rev.bottom + DIAMOND_LEN), (es_x, ev_span.y)]))
    edges.append(diamond_svg((es_x, ev_rev.bottom), "down", filled=True))
    edges.append(mult_svg(es_x + 12, ev_rev.bottom + 19, "1", "start"))
    edges.append(mult_svg(es_x + 12, ev_span.y - 8, "*", "start"))

    # 9. Composition: Goal "1" *-- "1..*" GoalRevision (straight down)
    gr_x = goal_rev.cx
    edges.append(polyline_svg([(gr_x, goal.bottom + DIAMOND_LEN), (gr_x, goal_rev.y)]))
    edges.append(diamond_svg((gr_x, goal.bottom), "down", filled=True))
    edges.append(mult_svg(gr_x + 12, goal.bottom + 19, "1", "start"))
    edges.append(mult_svg(gr_x + 12, goal_rev.y - 8, "1..*", "start"))

    # 10. Association: GoalRevision "*" -- "*" CriterionVersion (horizontal bridge)
    gr_cv_y = 824.0
    edges.append(polyline_svg([(goal_rev.right, gr_cv_y), (crit_ver.x, gr_cv_y)]))
    edges.append(mult_svg(goal_rev.right + 14, gr_cv_y - 7, "*", "middle"))
    edges.append(mult_svg(crit_ver.x - 14, gr_cv_y - 7, "*", "middle"))

    # 11. Composition: Criterion "1" *-- "1..*" CriterionVersion (clean outer-right channel x=1108, zero crossings!)
    c_out_x = 1108.0
    c_y = criterion.cy
    cv_y = crit_ver.cy
    edges.append(polyline_svg([(criterion.right + DIAMOND_LEN, c_y), (c_out_x, c_y), (c_out_x, cv_y), (crit_ver.right, cv_y)]))
    edges.append(diamond_svg((criterion.right, c_y), "right", filled=True))
    edges.append(mult_svg(criterion.right + 19, c_y - 10, "1", "start"))
    edges.append(mult_svg(crit_ver.right + 22, cv_y - 9, "1..*", "middle"))

    svg = build_svg("Class Diagram: Account, Goal, Catalog and Evidence", W, H, classes, edges)
    return svg, W, H


def make_cd02() -> Tuple[str, float, float]:
    """CD02: Inference, Assessment, Planning and Lifecycle (14 classes)."""
    W, H = 1140.0, 1225.0

    # Row 1: BackgroundJob | InferenceRun | MappingProposal
    bg_job = UmlClass(
        "BackgroundJob", "BackgroundJob",
        ["- jobId: UUID", "- kind: String", "- state: String", "- claimGeneration: long", "- leaseUntil: Instant", "- originCorrelationId: UUID"],
        ["+ claimSkipLocked(): boolean", "+ renewLease(): void", "+ commitIfValid(): boolean", "+ markTimedOut(): void"],
        x=42, y=62, w=234,
    )
    inf_run = UmlClass(
        "InferenceRun", "InferenceRun",
        ["- runId: UUID", "- taskKind: String", "- state: String", "- deadlineAt: Instant", "- methodVersion: String"],
        ["+ submit(): void", "+ cancel(): void", "+ isExpired(): boolean", "+ getStatus(): RunStatus"],
        x=378, y=62, w=224,
    )
    map_prop = UmlClass(
        "MappingProposal", "MappingProposal",
        ["- proposalId: UUID", "- criterionVersionId: UUID", "- rationale: String"],
        ["+ recordDecision(): MappingDecision"],
        x=720, y=82, w=254,
    )

    # Row 2: InferenceAdapter (abstract) | Assessment | MappingDecision
    adapter = UmlClass(
        "InferenceAdapter", "InferenceAdapter",
        ["- timeout: Duration", "- schemaVersion: String"],
        ["+ invoke(): RawResponse", "+ validateSchema(): boolean"],
        x=48, y=340, w=222, abstract=True,
    )
    assessment = UmlClass(
        "Assessment", "Assessment",
        ["- assessmentId: UUID", "- supportLevel: String", "- currentness: String", "- methodVersion: String"],
        ["+ aggregateSupport(): String", "+ listGaps(): List", "+ markHistorical(): void", "+ addDispute(): AssessmentDispute"],
        x=374, y=334, w=246,
    )
    map_dec = UmlClass(
        "MappingDecision", "MappingDecision",
        ["- decisionId: UUID", "- decisionNo: int", "- choice: String", "- reason: String"],
        ["+ confirm(): void", "+ correct(): void", "+ reject(): void"],
        x=736, y=334, w=220,
    )

    # Row 3: FakeInferenceAdapter & ExternalLlmAdapter (stacked cleanly left) | AssessmentDispute | PrioritySelection
    fake_ad = UmlClass(
        "FakeInferenceAdapter", "FakeInferenceAdapter",
        ["- fixtureId: String"],
        ["+ invoke(): RawResponse"],
        x=34, y=566, w=206,
    )
    ext_ad = UmlClass(
        "ExternalLlmAdapter", "ExternalLlmAdapter",
        ["- primaryModel: String", "- fallbackModel: String"],
        ["+ invoke(): RawResponse", "+ fallbackOnError(): RawResponse"],
        x=34, y=686, w=234,
    )
    dispute = UmlClass(
        "AssessmentDispute", "AssessmentDispute",
        ["- disputeId: UUID", "- reason: String", "- reviewTarget: String", "- createdAt: Instant"],
        ["+ getReviewDestination(): String"],
        x=374, y=590, w=230,
    )
    priority = UmlClass(
        "PrioritySelection", "PrioritySelection",
        ["- priorityId: UUID", "- gapId: String", "- reason: String", "- createdAt: Instant"],
        ["+ isCurrentBasis(): boolean"],
        x=736, y=590, w=220,
    )

    # Row 4: DeletionMarker | Action | PlanRevision
    deletion = UmlClass(
        "DeletionMarker", "DeletionMarker",
        ["- markerId: UUID", "- ownerId: UUID", "- targetScope: String", "- requestedAt: Instant"],
        ["+ blockAccess(): void", "+ replayOnRestore(): void"],
        x=34, y=854, w=214,
    )
    action = UmlClass(
        "Action", "Action",
        ["- actionId: UUID", "- title: String", "- expectedOutput: String", "- state: String"],
        ["+ edit(): void", "+ completeWithResult(): ActionResult", "+ pause(): void"],
        x=374, y=820, w=254,
    )
    plan_rev = UmlClass(
        "PlanRevision", "PlanRevision",
        ["- planRevisionId: UUID", "- versionNo: int", "- authoredBy: String", "- sourceAssessmentId: UUID"],
        ["+ appendStep(): Action", "+ getActions(): List"],
        x=732, y=820, w=236,
    )

    # Row 5: ActionResult
    act_res = UmlClass(
        "ActionResult", "ActionResult",
        ["- resultId: UUID", "- note: String", "- reference: String", "- recordedAt: Instant"],
        ["+ getSummary(): String"],
        x=392, y=1066, w=216,
    )

    classes = [bg_job, inf_run, map_prop, adapter, assessment, map_dec, fake_ad, ext_ad, dispute, priority, deletion, action, plan_rev, act_res]

    edges = []
    # 1. Composition: InferenceRun "1" *-- "1..*" BackgroundJob (horizontal left)
    y1 = 152.0
    edges.append(polyline_svg([(inf_run.x - DIAMOND_LEN, y1), (bg_job.right, y1)]))
    edges.append(diamond_svg((inf_run.x, y1), "left", filled=True))
    edges.append(mult_svg(inf_run.x - 20, y1 - 10, "1", "end"))
    edges.append(mult_svg(bg_job.right + 19, y1 - 9, "1..*", "middle"))

    # 2. Composition: InferenceRun "1" *-- "*" MappingProposal (horizontal right)
    y2 = 152.0
    edges.append(polyline_svg([(inf_run.right + DIAMOND_LEN, y2), (map_prop.x, y2)]))
    edges.append(diamond_svg((inf_run.right, y2), "right", filled=True))
    edges.append(mult_svg(inf_run.right + 20, y2 - 10, "1", "start"))
    edges.append(mult_svg(map_prop.x - 14, y2 - 9, "*", "middle"))

    # 3. Association: BackgroundJob "*" -- "0..1" InferenceAdapter (straight down)
    ad_x = adapter.cx
    edges.append(polyline_svg([(ad_x, bg_job.bottom), (ad_x, adapter.y)]))
    edges.append(mult_svg(ad_x + 12, bg_job.bottom + 18, "*", "start"))
    edges.append(mult_svg(ad_x + 12, adapter.y - 8, "0..1", "start"))

    # 4. Generalization: InferenceAdapter <|-- FakeInferenceAdapter, ExternalLlmAdapter (single unbroken left vertical bus x=18)
    bus_x = 18.0
    bus_top_y = 514.0
    edges.append(polyline_svg([(ext_ad.x, ext_ad.cy), (bus_x, ext_ad.cy), (bus_x, bus_top_y), (adapter.cx, bus_top_y), (adapter.cx, adapter.bottom + TRI_LEN)]))
    edges.append(polyline_svg([(fake_ad.x, fake_ad.cy), (bus_x, fake_ad.cy)]))
    edges.append(triangle_up_svg((adapter.cx, adapter.bottom)))

    # 5. Association: InferenceRun "0..1" -- "*" Assessment (straight down)
    as_x = inf_run.cx
    edges.append(polyline_svg([(as_x, inf_run.bottom), (as_x, assessment.y)]))
    edges.append(mult_svg(as_x + 12, inf_run.bottom + 18, "0..1", "start"))
    edges.append(mult_svg(as_x + 12, assessment.y - 8, "*", "start"))

    # 6. Composition: MappingProposal "1" *-- "*" MappingDecision (straight down)
    md_x = map_dec.cx
    edges.append(polyline_svg([(md_x, map_prop.bottom + DIAMOND_LEN), (md_x, map_dec.y)]))
    edges.append(diamond_svg((md_x, map_prop.bottom), "down", filled=True))
    edges.append(mult_svg(md_x + 12, map_prop.bottom + 19, "1", "start"))
    edges.append(mult_svg(md_x + 12, map_dec.y - 8, "*", "start"))

    # 7. Composition: Assessment "1" *-- "*" AssessmentDispute (port x=489, straight down)
    disp_x = dispute.cx
    edges.append(polyline_svg([(disp_x, assessment.bottom + DIAMOND_LEN), (disp_x, dispute.y)]))
    edges.append(diamond_svg((disp_x, assessment.bottom), "down", filled=True))
    edges.append(mult_svg(disp_x - 12, assessment.bottom + 19, "1", "end"))
    edges.append(mult_svg(disp_x - 12, dispute.y - 8, "*", "end"))

    # 8. Association: Assessment "1" -- "*" PrioritySelection (separate port x=582 -> PrioritySelection top x=846, y=546)
    p_as_x = 582.0
    pr_top_x = priority.cx
    edges.append(polyline_svg([(p_as_x, assessment.bottom), (p_as_x, 546.0), (pr_top_x, 546.0), (pr_top_x, priority.y)]))
    edges.append(mult_svg(p_as_x + 11, assessment.bottom + 18, "1", "start"))
    edges.append(mult_svg(pr_top_x + 12, priority.y - 8, "*", "start"))

    # 9. Association: DeletionMarker "*" -- "*" Assessment (dedicated vertical channel x=316 -> Assessment bottom-left port x=402)
    del_ch_x = 316.0
    as_del_x = 402.0
    edges.append(polyline_svg([(deletion.right, deletion.cy), (del_ch_x, deletion.cy), (del_ch_x, 546.0), (as_del_x, 546.0), (as_del_x, assessment.bottom)]))
    edges.append(mult_svg(deletion.right + 14, deletion.cy - 8, "*", "middle"))
    edges.append(mult_svg(as_del_x - 12, assessment.bottom + 18, "*", "end"))

    # 10. Association: PrioritySelection "0..1" -- "*" PlanRevision (straight down)
    pr_x = priority.cx
    edges.append(polyline_svg([(pr_x, priority.bottom), (pr_x, plan_rev.y)]))
    edges.append(mult_svg(pr_x + 12, priority.bottom + 18, "0..1", "start"))
    edges.append(mult_svg(pr_x + 12, plan_rev.y - 8, "*", "start"))

    # 11. Aggregation: PlanRevision "1" o-- "*" Action (horizontal left)
    y_pa = 880.0
    edges.append(polyline_svg([(plan_rev.x - DIAMOND_LEN, y_pa), (action.right, y_pa)]))
    edges.append(diamond_svg((plan_rev.x, y_pa), "left", filled=False))
    edges.append(mult_svg(plan_rev.x - 20, y_pa - 10, "1", "end"))
    edges.append(mult_svg(action.right + 14, y_pa - 9, "*", "middle"))

    # 12. Composition: Action "1" *-- "*" ActionResult (straight down)
    ar_x = act_res.cx
    edges.append(polyline_svg([(ar_x, action.bottom + DIAMOND_LEN), (ar_x, act_res.y)]))
    edges.append(diamond_svg((ar_x, action.bottom), "down", filled=True))
    edges.append(mult_svg(ar_x + 12, action.bottom + 19, "1", "start"))
    edges.append(mult_svg(ar_x + 12, act_res.y - 8, "*", "start"))

    svg = build_svg("Class Diagram: Inference, Assessment, Planning and Lifecycle", W, H, classes, edges)
    return svg, W, H


def save_diagram(name: str, svg_text: str, base_dir: str) -> None:
    svg_dir = os.path.join(base_dir, "diagrams", "class-diagrams")
    pdf_dir = os.path.join(base_dir, "images", "class-diagrams")
    os.makedirs(svg_dir, exist_ok=True)
    os.makedirs(pdf_dir, exist_ok=True)
    svg_path = os.path.join(svg_dir, f"{name}.svg")
    pdf_path = os.path.join(pdf_dir, f"{name}.pdf")
    svg_bytes = svg_text.encode("utf-8")
    with open(svg_path, "wb") as f:
        f.write(svg_bytes)
    doc = pymupdf.open(stream=svg_bytes, filetype="svg")
    pdf_bytes = doc.convert_to_pdf()
    doc.close()
    with open(pdf_path, "wb") as f:
        f.write(pdf_bytes)
    pdoc = pymupdf.open(pdf_path)
    r = pdoc[0].rect
    print(f"OK {name}: svg={len(svg_bytes)}B, pdf={len(pdf_bytes)}B, size={r.width:.0f}x{r.height:.0f}pt (w/h={r.width/r.height:.2f})")
    pdoc.close()


def main() -> None:
    base = r"D:\BachKhoa\capstone\capstone\report"
    svg1, _, _ = make_cd01()
    save_diagram("cd01-core-classes", svg1, base)
    svg2, _, _ = make_cd02()
    save_diagram("cd02-inference-planning-classes", svg2, base)


if __name__ == "__main__":
    main()
