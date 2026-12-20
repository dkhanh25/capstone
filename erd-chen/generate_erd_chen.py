#!/usr/bin/env python3
"""Deterministic pure black-and-white Chen's Notation ERD generator (SVG -> PNG)."""
from dataclasses import dataclass
from html import escape
import math
import os
from typing import List, Tuple
import pymupdf

FONT = "Liberation Sans, Arial, Helvetica, sans-serif"
BG = "#FFFFFF"
FG = "#000000"


@dataclass
class Box:
    label: str
    cx: float
    cy: float
    w: float
    h: float
    weak: bool = False

    @property
    def left(self) -> float: return self.cx - self.w / 2
    @property
    def right(self) -> float: return self.cx + self.w / 2
    @property
    def top(self) -> float: return self.cy - self.h / 2
    @property
    def bottom(self) -> float: return self.cy + self.h / 2
    @property
    def bbox(self) -> Tuple[float, float, float, float]:
        return (self.left, self.top, self.right, self.bottom)


@dataclass
class Diamond:
    label: str
    cx: float
    cy: float
    rx: float
    ry: float
    identifying: bool = False

    @property
    def left(self) -> float: return self.cx - self.rx
    @property
    def right(self) -> float: return self.cx + self.rx
    @property
    def top(self) -> float: return self.cy - self.ry
    @property
    def bottom(self) -> float: return self.cy + self.ry
    @property
    def bbox(self) -> Tuple[float, float, float, float]:
        return (self.left, self.top, self.right, self.bottom)


@dataclass
class Oval:
    label: str
    cx: float
    cy: float
    rx: float
    ry: float
    key: bool = False
    partial_key: bool = False
    multivalued: bool = False
    derived: bool = False

    @property
    def bbox(self) -> Tuple[float, float, float, float]:
        return (self.cx - self.rx, self.cy - self.ry, self.cx + self.rx, self.cy + self.ry)


def rect_intersect_edge(cx: float, cy: float, w: float, h: float, tx: float, ty: float) -> Tuple[float, float]:
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return (cx, cy)
    sx = (w / 2) / abs(dx) if dx != 0 else float("inf")
    sy = (h / 2) / abs(dy) if dy != 0 else float("inf")
    s = min(sx, sy)
    return (cx + dx * s, cy + dy * s)


def diamond_intersect_edge(cx: float, cy: float, rx: float, ry: float, tx: float, ty: float) -> Tuple[float, float]:
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return (cx, cy)
    denom = abs(dx) / rx + abs(dy) / ry
    s = 1.0 / denom
    return (cx + dx * s, cy + dy * s)


def oval_intersect_edge(cx: float, cy: float, rx: float, ry: float, tx: float, ty: float) -> Tuple[float, float]:
    dx, dy = tx - cx, ty - cy
    if dx == 0 and dy == 0:
        return (cx, cy)
    denom = math.sqrt((dx / rx) ** 2 + (dy / ry) ** 2)
    s = 1.0 / denom
    return (cx + dx * s, cy + dy * s)


def line_svg(p1: Tuple[float, float], p2: Tuple[float, float], total: bool = False, width: float = 1.35) -> str:
    x1, y1 = p1
    x2, y2 = p2
    if not total:
        return f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="{FG}" stroke-width="{width}"/>'
    dx, dy = x2 - x1, y2 - y1
    L = math.hypot(dx, dy)
    if L < 1e-6:
        return ""
    nx, ny = -dy / L * 2.1, dx / L * 2.1
    return (
        f'<line x1="{x1 + nx:.1f}" y1="{y1 + ny:.1f}" x2="{x2 + nx:.1f}" y2="{y2 + ny:.1f}" stroke="{FG}" stroke-width="1.25"/>\n'
        f'<line x1="{x1 - nx:.1f}" y1="{y1 - ny:.1f}" x2="{x2 - nx:.1f}" y2="{y2 - ny:.1f}" stroke="{FG}" stroke-width="1.25"/>'
    )


def entity_svg(b: Box) -> str:
    out = [f'<rect x="{b.left:.1f}" y="{b.top:.1f}" width="{b.w:.1f}" height="{b.h:.1f}" fill="{BG}" stroke="{FG}" stroke-width="1.6"/>']
    if b.weak:
        ins = 4.5
        out.append(f'<rect x="{b.left + ins:.1f}" y="{b.top + ins:.1f}" width="{b.w - 2*ins:.1f}" height="{b.h - 2*ins:.1f}" fill="none" stroke="{FG}" stroke-width="1.2"/>')
    out.append(f'<text x="{b.cx:.1f}" y="{b.cy + 4.5:.1f}" text-anchor="middle" font-family="{FONT}" font-size="12.5" font-weight="bold" fill="{FG}">{escape(b.label)}</text>')
    return "\n".join(out)


def diamond_svg(d: Diamond) -> str:
    def pts(rx: float, ry: float) -> str:
        return f"{d.cx:.1f},{d.cy - ry:.1f} {d.cx + rx:.1f},{d.cy:.1f} {d.cx:.1f},{d.cy + ry:.1f} {d.cx - rx:.1f},{d.cy:.1f}"
    out = [f'<polygon points="{pts(d.rx, d.ry)}" fill="{BG}" stroke="{FG}" stroke-width="1.5"/>']
    if d.identifying:
        out.append(f'<polygon points="{pts(d.rx - 7.0, d.ry - 5.2)}" fill="none" stroke="{FG}" stroke-width="1.2"/>')
    out.append(f'<text x="{d.cx:.1f}" y="{d.cy + 3.8:.1f}" text-anchor="middle" font-family="{FONT}" font-size="10.2" font-weight="bold" fill="{FG}">{escape(d.label)}</text>')
    return "\n".join(out)


def oval_svg(o: Oval) -> str:
    dash = ' stroke-dasharray="4,3"' if o.derived else ""
    out = [f'<ellipse cx="{o.cx:.1f}" cy="{o.cy:.1f}" rx="{o.rx:.1f}" ry="{o.ry:.1f}" fill="{BG}" stroke="{FG}" stroke-width="1.2"{dash}/>']
    if o.multivalued:
        out.append(f'<ellipse cx="{o.cx:.1f}" cy="{o.cy:.1f}" rx="{o.rx - 3.5:.1f}" ry="{o.ry - 3.5:.1f}" fill="none" stroke="{FG}" stroke-width="1.1"/>')
    out.append(f'<text x="{o.cx:.1f}" y="{o.cy + 3.6:.1f}" text-anchor="middle" font-family="{FONT}" font-size="10.2" fill="{FG}">{escape(o.label)}</text>')
    tw = max(14.0, len(o.label) * 5.6)
    if o.key:
        out.append(f'<line x1="{o.cx - tw/2:.1f}" y1="{o.cy + 6.0:.1f}" x2="{o.cx + tw/2:.1f}" y2="{o.cy + 6.0:.1f}" stroke="{FG}" stroke-width="1.1"/>')
    elif o.partial_key:
        out.append(f'<line x1="{o.cx - tw/2:.1f}" y1="{o.cy + 6.0:.1f}" x2="{o.cx + tw/2:.1f}" y2="{o.cy + 6.0:.1f}" stroke="{FG}" stroke-width="1.1" stroke-dasharray="3.2,2.2"/>')
    return "\n".join(out)


def card_label_svg(p_entity: Tuple[float, float], p_rel: Tuple[float, float], text: str, side: float = 1.0, frac: float = 0.42) -> str:
    x1, y1 = p_entity
    x2, y2 = p_rel
    dx, dy = x2 - x1, y2 - y1
    L = math.hypot(dx, dy)
    if L < 1e-6:
        return ""
    mx, my = x1 + dx * frac, y1 + dy * frac
    nx, ny = -dy / L * 16.0 * side, dx / L * 16.0 * side
    return (
        f'<text x="{mx + nx:.1f}" y="{my + ny + 4.5:.1f}" text-anchor="middle" '
        f'font-family="{FONT}" font-size="13" font-weight="bold" fill="{FG}">{escape(text)}</text>'
    )


def validate_no_overlaps(name: str, items: List[Tuple[str, Tuple[float, float, float, float]]]) -> None:
    overlaps = []
    for i in range(len(items)):
        for j in range(i + 1, len(items)):
            n1, (l1, t1, r1, b1) = items[i]
            n2, (l2, t2, r2, b2) = items[j]
            pad = 4.0
            if not (r1 + pad < l2 or r2 + pad < l1 or b1 + pad < t2 or b2 + pad < t1):
                overlaps.append((n1, n2))
    if overlaps:
        print(f"OVERLAP WARN [{name}]: {overlaps}")


def add_attr(owner: Box, ax: float, ay: float, label: str, ovals: List[Oval], lines: List[str],
             key: bool = False, partial_key: bool = False) -> None:
    rx = max(30.0, len(label) * 3.45 + 14.0)
    ry = 15.5
    o = Oval(label, ax, ay, rx, ry, key=key, partial_key=partial_key)
    ovals.append(o)
    p1 = rect_intersect_edge(owner.cx, owner.cy, owner.w, owner.h, ax, ay)
    p2 = oval_intersect_edge(ax, ay, rx, ry, owner.cx, owner.cy)
    lines.append(line_svg(p1, p2, total=False, width=1.1))


def connect_rel(ent: Box, rel: Diamond, card: str, total: bool, lines: List[str], cards: List[str],
                side: float = 1.0, frac: float = 0.42) -> None:
    p1 = rect_intersect_edge(ent.cx, ent.cy, ent.w, ent.h, rel.cx, rel.cy)
    p2 = diamond_intersect_edge(rel.cx, rel.cy, rel.rx, rel.ry, ent.cx, ent.cy)
    lines.append(line_svg(p1, p2, total=total))
    cards.append(card_label_svg(p1, p2, card, side=side, frac=frac))


def render_svg_to_png(title: str, W: float, H: float, boxes: List[Box], diamonds: List[Diamond],
                      ovals: List[Oval], lines: List[str], cards: List[str], out_prefix: str) -> None:
    items = [(f"E:{b.label}", b.bbox) for b in boxes] + [(f"R:{d.label}", d.bbox) for d in diamonds] + [(f"A:{o.label}@{int(o.cx)},{int(o.cy)}", o.bbox) for o in ovals]
    validate_no_overlaps(os.path.basename(out_prefix), items)
    svg = "\n".join([
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{W:.0f}" height="{H:.0f}" viewBox="0 0 {W:.0f} {H:.0f}">',
        f'<rect x="0" y="0" width="{W:.0f}" height="{H:.0f}" fill="{BG}"/>',
        f'<text x="{W/2:.1f}" y="38" text-anchor="middle" font-family="{FONT}" font-size="20" font-weight="bold" fill="{FG}">{escape(title)}</text>',
        '<g id="lines">', *lines, '</g>',
        '<g id="shapes">', *(entity_svg(b) for b in boxes), *(diamond_svg(d) for d in diamonds), *(oval_svg(o) for o in ovals), '</g>',
        '<g id="cards">', *cards, '</g>',
        '</svg>',
    ])
    svg_path = out_prefix + ".svg"
    png_path = out_prefix + ".png"
    svg_bytes = svg.encode("utf-8")
    with open(svg_path, "wb") as f:
        f.write(svg_bytes)
    doc = pymupdf.open(stream=svg_bytes, filetype="svg")
    pix = doc[0].get_pixmap(matrix=pymupdf.Matrix(1.6, 1.6))
    pix.save(png_path)
    doc.close()
    print(f"OK {os.path.basename(out_prefix)}: {pix.width}x{pix.height}px, {len(boxes)}E/{len(diamonds)}R/{len(ovals)}A")


def build_erd01(out_dir: str) -> None:
    W, H = 1520.0, 1010.0
    boxes, diamonds, ovals, lines, cards = [], [], [], [], []

    account = Box("ACCOUNT", 760, 130, 150, 50)
    goal = Box("GOAL", 250, 340, 140, 50)
    criterion = Box("CRITERION", 760, 340, 155, 50)
    evidence = Box("EVIDENCE", 1270, 340, 150, 50)
    goal_rev = Box("GOAL_REVISION", 250, 620, 185, 54, weak=True)
    crit_ver = Box("CRITERION_VERSION", 760, 620, 210, 54, weak=True)
    ev_rev = Box("EVIDENCE_REVISION", 1270, 620, 210, 54, weak=True)
    ev_span = Box("EVIDENCE_SPAN", 1270, 880, 185, 54, weak=True)
    boxes = [account, goal, criterion, evidence, goal_rev, crit_ver, ev_rev, ev_span]

    r_og = Diamond("OWNS_GOAL", 480, 225, 74, 34)
    r_oc = Diamond("OWNS_CRITERION", 760, 232, 88, 34)
    r_oe = Diamond("OWNS_EVIDENCE", 1040, 225, 86, 34)
    r_hg = Diamond("HAS_GOAL_REV", 250, 480, 84, 36, identifying=True)
    r_hc = Diamond("HAS_VERSION", 760, 480, 82, 36, identifying=True)
    r_he = Diamond("HAS_EV_REV", 1270, 480, 80, 36, identifying=True)
    r_hs = Diamond("HAS_SPAN", 1270, 752, 74, 36, identifying=True)
    r_gc = Diamond("GOAL_CRITERION", 500, 760, 88, 36)
    diamonds = [r_og, r_oc, r_oe, r_hg, r_hc, r_he, r_hs, r_gc]

    # Connections (strict Chen cardinality & participation)
    connect_rel(account, r_og, "1", False, lines, cards, side=-1, frac=0.40)
    connect_rel(goal, r_og, "N", True, lines, cards, side=-1, frac=0.40)

    connect_rel(account, r_oc, "1", False, lines, cards, side=1, frac=0.48)
    connect_rel(criterion, r_oc, "N", False, lines, cards, side=1, frac=0.48)

    connect_rel(account, r_oe, "1", False, lines, cards, side=1, frac=0.40)
    connect_rel(evidence, r_oe, "N", True, lines, cards, side=1, frac=0.40)

    connect_rel(goal, r_hg, "1", True, lines, cards, side=-1, frac=0.48)
    connect_rel(goal_rev, r_hg, "N", True, lines, cards, side=-1, frac=0.48)

    connect_rel(criterion, r_hc, "1", True, lines, cards, side=1, frac=0.48)
    connect_rel(crit_ver, r_hc, "N", True, lines, cards, side=1, frac=0.48)

    connect_rel(evidence, r_he, "1", True, lines, cards, side=1, frac=0.48)
    connect_rel(ev_rev, r_he, "N", True, lines, cards, side=1, frac=0.48)

    connect_rel(ev_rev, r_hs, "1", False, lines, cards, side=1, frac=0.48)
    connect_rel(ev_span, r_hs, "N", True, lines, cards, side=1, frac=0.48)

    connect_rel(goal_rev, r_gc, "M", False, lines, cards, side=-1, frac=0.42)
    connect_rel(crit_ver, r_gc, "N", False, lines, cards, side=1, frac=0.42)

    # Attributes (NO FK attributes, solid underline for strong PK, dashed underline for partial key)
    add_attr(account, 695, 76, "id", ovals, lines, key=True)
    add_attr(account, 825, 76, "state", ovals, lines)

    add_attr(goal, 108, 304, "id", ovals, lines, key=True)
    add_attr(goal, 108, 376, "state", ovals, lines)

    add_attr(criterion, 610, 312, "id", ovals, lines, key=True)
    add_attr(criterion, 610, 376, "scope", ovals, lines)

    add_attr(evidence, 1412, 304, "id", ovals, lines, key=True)
    add_attr(evidence, 1422, 376, "sourceKind", ovals, lines)

    add_attr(goal_rev, 92, 588, "revisionNo", ovals, lines, partial_key=True)
    add_attr(goal_rev, 92, 654, "id", ovals, lines)

    add_attr(crit_ver, 928, 566, "versionNo", ovals, lines, partial_key=True)
    add_attr(crit_ver, 944, 620, "id", ovals, lines)
    add_attr(crit_ver, 932, 676, "status", ovals, lines)

    add_attr(ev_rev, 1434, 588, "revisionNo", ovals, lines, partial_key=True)
    add_attr(ev_rev, 1434, 654, "id", ovals, lines)

    add_attr(ev_span, 1110, 880, "id", ovals, lines, partial_key=True)
    add_attr(ev_span, 1426, 880, "locator", ovals, lines)

    render_svg_to_png("ERD 01 — Mục tiêu, minh chứng và tiêu chí (Chen's Notation)", W, H, boxes, diamonds, ovals, lines, cards, os.path.join(out_dir, "erd-01-chen"))


def build_erd02(out_dir: str) -> None:
    W, H = 1580.0, 1040.0
    boxes, diamonds, ovals, lines, cards = [], [], [], [], []

    goal_rev = Box("GOAL_REVISION", 760, 128, 175, 50)
    ev_rev = Box("EVIDENCE_REVISION", 270, 390, 200, 50)
    crit_ver = Box("CRITERION_VERSION", 500, 185, 200, 50)
    inf_run = Box("INFERENCE_RUN", 760, 390, 180, 50)
    goal = Box("GOAL", 1255, 390, 140, 50)
    map_prop = Box("MAPPING_PROPOSAL", 760, 676, 205, 50)
    map_dec = Box("MAPPING_DECISION", 760, 930, 205, 54, weak=True)
    assessment = Box("ASSESSMENT", 1255, 676, 165, 50)
    as_src = Box("ASSESSMENT_SOURCE", 1255, 930, 215, 54, weak=True)
    boxes = [goal_rev, ev_rev, crit_ver, inf_run, goal, map_prop, map_dec, assessment, as_src]

    r_tr = Diamond("TRIGGERS_RUN", 760, 260, 82, 34)
    r_re = Diamond("RUN_EVIDENCE", 520, 390, 84, 34)
    r_rc = Diamond("RUN_CRITERION", 575, 290, 84, 34)
    r_pr = Diamond("PROPOSES", 760, 532, 72, 34)
    r_hd = Diamond("HAS_DECISION", 760, 804, 84, 36, identifying=True)
    r_pd = Diamond("PRODUCES", 1015, 532, 72, 34)
    r_ha = Diamond("HAS_ASSESSMENT", 1255, 532, 88, 34)
    r_cs = Diamond("CITES_SOURCE", 1255, 804, 84, 36, identifying=True)
    diamonds = [r_tr, r_re, r_rc, r_pr, r_hd, r_pd, r_ha, r_cs]

    connect_rel(goal_rev, r_tr, "1", False, lines, cards, side=1, frac=0.45)
    connect_rel(inf_run, r_tr, "N", True, lines, cards, side=1, frac=0.45)

    connect_rel(ev_rev, r_re, "M", False, lines, cards, side=-1, frac=0.44)
    connect_rel(inf_run, r_re, "N", False, lines, cards, side=-1, frac=0.44)

    connect_rel(crit_ver, r_rc, "M", False, lines, cards, side=-1, frac=0.52)
    connect_rel(inf_run, r_rc, "N", False, lines, cards, side=1, frac=0.45)

    connect_rel(inf_run, r_pr, "1", False, lines, cards, side=-1, frac=0.46)
    connect_rel(map_prop, r_pr, "N", True, lines, cards, side=-1, frac=0.46)

    connect_rel(map_prop, r_hd, "1", False, lines, cards, side=-1, frac=0.46)
    connect_rel(map_dec, r_hd, "N", True, lines, cards, side=-1, frac=0.46)

    connect_rel(inf_run, r_pd, "1", False, lines, cards, side=1, frac=0.40)
    connect_rel(assessment, r_pd, "N", False, lines, cards, side=-1, frac=0.40)

    connect_rel(goal, r_ha, "1", False, lines, cards, side=1, frac=0.46)
    connect_rel(assessment, r_ha, "N", True, lines, cards, side=1, frac=0.46)

    connect_rel(assessment, r_cs, "1", False, lines, cards, side=1, frac=0.46)
    connect_rel(as_src, r_cs, "N", True, lines, cards, side=1, frac=0.46)

    # Attributes
    add_attr(goal_rev, 922, 102, "id", ovals, lines, key=True)
    add_attr(goal_rev, 938, 158, "revisionNo", ovals, lines, partial_key=False)

    add_attr(ev_rev, 92, 354, "id", ovals, lines, key=True)
    add_attr(ev_rev, 92, 428, "revisionNo", ovals, lines)

    add_attr(crit_ver, 314, 156, "id", ovals, lines, key=True)
    add_attr(crit_ver, 332, 214, "versionNo", ovals, lines)
    add_attr(crit_ver, 500, 114, "status", ovals, lines)

    add_attr(inf_run, 920, 344, "id", ovals, lines, key=True)
    add_attr(inf_run, 948, 392, "state", ovals, lines)
    add_attr(inf_run, 934, 442, "deadlineAt", ovals, lines)

    add_attr(goal, 1396, 360, "id", ovals, lines, key=True)
    add_attr(goal, 1396, 422, "state", ovals, lines)

    add_attr(map_prop, 592, 676, "id", ovals, lines, key=True)

    add_attr(map_dec, 586, 896, "decisionNo", ovals, lines, partial_key=True)
    add_attr(map_dec, 586, 956, "id", ovals, lines)
    add_attr(map_dec, 932, 930, "choice", ovals, lines)

    add_attr(assessment, 1424, 622, "id", ovals, lines, key=True)
    add_attr(assessment, 1442, 676, "support", ovals, lines)
    add_attr(assessment, 1434, 730, "currentness", ovals, lines)

    add_attr(as_src, 1468, 930, "sourceReferences", ovals, lines, partial_key=True)

    render_svg_to_png("ERD 02 — Lượt suy luận và căn cứ đánh giá (Chen's Notation)", W, H, boxes, diamonds, ovals, lines, cards, os.path.join(out_dir, "erd-02-chen"))


def build_erd03(out_dir: str) -> None:
    W, H = 1860.0, 1140.0
    boxes, diamonds, ovals, lines, cards = [], [], [], [], []

    account = Box("ACCOUNT", 1120, 118, 148, 48)
    goal = Box("GOAL", 700, 326, 136, 48)
    export = Box("EXPORT", 1220, 326, 140, 48)
    del_req = Box("DELETE_REQUEST", 1560, 326, 185, 48)
    del_mark = Box("DELETION_MARKER", 1560, 560, 200, 52, weak=True)

    plan_rev = Box("PLAN_REVISION", 232, 585, 175, 48)
    action = Box("ACTION", 500, 585, 140, 48)
    review = Box("REVIEW", 825, 585, 140, 48)
    reminder = Box("REMINDER", 1165, 585, 155, 48)

    act_rev = Box("ACTION_REVISION", 455, 825, 190, 52, weak=True)
    act_res = Box("ACTION_RESULT", 790, 825, 170, 48)
    delivery = Box("DELIVERY", 1165, 825, 150, 48)
    del_att = Box("DELIVERY_ATTEMPT", 1165, 1052, 200, 52, weak=True)

    boxes = [account, goal, export, del_req, del_mark, plan_rev, action, review, reminder, act_rev, act_res, delivery, del_att]

    r_hg = Diamond("HAS_GOAL", 900, 224, 68, 32)
    r_re = Diamond("REQUESTS_EXPORT", 1170, 224, 88, 32)
    r_rd = Diamond("REQUESTS_DELETE", 1390, 224, 88, 32)
    r_cm = Diamond("CREATES_MARKER", 1560, 444, 88, 34, identifying=True)

    r_hpr = Diamond("HAS_PLAN_REV", 395, 456, 78, 32)
    r_ha = Diamond("HAS_ACTION", 590, 456, 72, 32)
    r_hrv = Diamond("HAS_REVIEW", 765, 456, 72, 32)
    r_hrm = Diamond("HAS_REMINDER", 985, 456, 80, 32)

    r_har = Diamond("HAS_ACT_REV", 478, 704, 78, 34, identifying=True)
    r_rr = Diamond("RECORDS_RESULT", 685, 704, 82, 32)
    r_pa = Diamond("PLAN_ACTION", 232, 825, 78, 32)
    r_sch = Diamond("SCHEDULES", 1165, 704, 72, 32)
    r_att = Diamond("ATTEMPTS", 1165, 938, 72, 34, identifying=True)

    diamonds = [r_hg, r_re, r_rd, r_cm, r_hpr, r_ha, r_hrv, r_hrm, r_har, r_rr, r_pa, r_sch, r_att]

    connect_rel(account, r_hg, "1", False, lines, cards, side=-1, frac=0.40)
    connect_rel(goal, r_hg, "N", True, lines, cards, side=-1, frac=0.40)

    connect_rel(account, r_re, "1", False, lines, cards, side=-1, frac=0.42)
    connect_rel(export, r_re, "N", True, lines, cards, side=-1, frac=0.42)

    connect_rel(account, r_rd, "1", False, lines, cards, side=1, frac=0.38)
    connect_rel(del_req, r_rd, "N", True, lines, cards, side=1, frac=0.38)

    connect_rel(del_req, r_cm, "1", False, lines, cards, side=1, frac=0.46)
    connect_rel(del_mark, r_cm, "N", True, lines, cards, side=1, frac=0.46)

    connect_rel(goal, r_hpr, "1", False, lines, cards, side=-1, frac=0.36)
    connect_rel(plan_rev, r_hpr, "N", True, lines, cards, side=-1, frac=0.36)

    connect_rel(goal, r_ha, "1", False, lines, cards, side=-1, frac=0.42)
    connect_rel(action, r_ha, "N", True, lines, cards, side=-1, frac=0.42)

    connect_rel(goal, r_hrv, "1", False, lines, cards, side=1, frac=0.42)
    connect_rel(review, r_hrv, "N", True, lines, cards, side=1, frac=0.42)

    connect_rel(goal, r_hrm, "1", False, lines, cards, side=1, frac=0.36)
    connect_rel(reminder, r_hrm, "N", True, lines, cards, side=1, frac=0.36)

    connect_rel(action, r_har, "1", True, lines, cards, side=-1, frac=0.46)
    connect_rel(act_rev, r_har, "N", True, lines, cards, side=-1, frac=0.46)

    connect_rel(action, r_rr, "1", False, lines, cards, side=1, frac=0.42)
    connect_rel(act_res, r_rr, "N", True, lines, cards, side=1, frac=0.42)

    connect_rel(plan_rev, r_pa, "M", False, lines, cards, side=-1, frac=0.42)
    connect_rel(act_rev, r_pa, "N", False, lines, cards, side=-1, frac=0.42)

    connect_rel(reminder, r_sch, "1", False, lines, cards, side=1, frac=0.46)
    connect_rel(delivery, r_sch, "N", True, lines, cards, side=1, frac=0.46)

    connect_rel(delivery, r_att, "1", False, lines, cards, side=1, frac=0.46)
    connect_rel(del_att, r_att, "N", True, lines, cards, side=1, frac=0.46)

    # Attributes
    add_attr(account, 1045, 68, "id", ovals, lines, key=True)
    add_attr(account, 1195, 68, "state", ovals, lines)

    add_attr(goal, 578, 304, "id", ovals, lines, key=True)
    add_attr(goal, 578, 354, "state", ovals, lines)

    add_attr(export, 1365, 294, "id", ovals, lines, key=True)
    add_attr(export, 1378, 342, "state", ovals, lines)
    add_attr(export, 1352, 392, "expiresAt", ovals, lines)

    add_attr(del_req, 1742, 302, "id", ovals, lines, key=True)
    add_attr(del_req, 1742, 352, "state", ovals, lines)

    add_attr(del_mark, 1762, 532, "targetIdentity", ovals, lines, partial_key=True)
    add_attr(del_mark, 1756, 594, "deletedAt", ovals, lines)

    add_attr(plan_rev, 66, 558, "id", ovals, lines, key=True)
    add_attr(plan_rev, 66, 616, "versionNo", ovals, lines)

    add_attr(action, 366, 560, "id", ovals, lines, key=True)
    add_attr(action, 366, 614, "state", ovals, lines)

    add_attr(review, 962, 558, "id", ovals, lines, key=True)
    add_attr(review, 962, 614, "context", ovals, lines)

    add_attr(reminder, 1336, 534, "id", ovals, lines, key=True)
    add_attr(reminder, 1374, 586, "scheduleVersion", ovals, lines)
    add_attr(reminder, 1334, 638, "dueAt", ovals, lines)

    add_attr(act_rev, 405, 926, "revisionNo", ovals, lines, partial_key=True)
    add_attr(act_rev, 520, 926, "id", ovals, lines)

    add_attr(act_res, 790, 916, "id", ovals, lines, key=True)
    add_attr(act_res, 956, 825, "noteOrReference", ovals, lines)

    add_attr(delivery, 1332, 772, "id", ovals, lines, key=True)
    add_attr(delivery, 1344, 822, "dueAt", ovals, lines)
    add_attr(delivery, 1340, 872, "channel", ovals, lines)
    add_attr(delivery, 1002, 754, "state", ovals, lines)

    add_attr(del_att, 992, 1052, "id", ovals, lines, partial_key=True)
    add_attr(del_att, 1348, 1052, "outcome", ovals, lines)

    render_svg_to_png("ERD 03 — Kế hoạch, rà soát và vòng đời (Chen's Notation)", W, H, boxes, diamonds, ovals, lines, cards, os.path.join(out_dir, "erd-03-chen"))


def main() -> None:
    out_dir = r"D:\BachKhoa\capstone\capstone\erd-chen"
    os.makedirs(out_dir, exist_ok=True)
    build_erd01(out_dir)
    build_erd02(out_dir)
    build_erd03(out_dir)


if __name__ == "__main__":
    main()
