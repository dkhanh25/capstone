---
type: "Design"
title: "First visit and mobile navigation"
description: "Public product walkthrough and responsive workspace navigation."
tags: ["frontend", "UC00", "UC01"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-26T09:00:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"RP12","resource":"/report/research/rp12-ui-ux.md","title":"UI and UX"}]
---

# First visit and mobile navigation

## First visit

At `/`, visitors can sign in, register or scroll through a four-step example without an account. The example follows one learner testing the range 1–5. All steps appear in reading order, with anchor links for direct access. The example never loads or writes learner data.

1. **Mục tiêu** sets the skill and practice duration.
2. **Tiêu chí** identifies which inputs the learner should check.
3. **Minh chứng** shows three results and one missing check.
4. **Kế hoạch** proposes one concrete check for the next session.

A stored session takes the root shortcut to the protected goals page, where the server checks access. Keep [direct entry](uc00-access.md) on the requested path. Reopen the walkthrough at `/guide` from the workspace, sign-in form or empty goals page.

## Workspace

The [M08.17 export](../../report/images/eterate/mobile-plan-draft.png) shows a persistent bottom bar with a highlighted icon, top marker, label and **Thêm**. Below 768 CSS pixels, use five destinations and reserve space for the bar and the device safe area.

| Control | Destination |
| --- | --- |
| Hôm nay | Next practice step for the selected goal |
| Mục tiêu | Goal list and details |
| Kế hoạch | Plan for the selected goal |
| Minh chứng | Evidence for the selected goal |
| Thêm | Bottom sheet with Bộ tiêu chí, Lịch sử when enabled, and Hướng dẫn |

The desktop sidebar exposes the same destinations directly. Carry the visible goal ID between workspace pages. Selecting a row updates the URL so reload and browser history preserve the choice. Changing the list page or filter clears the explicit selection.

On return to **Mục tiêu**, resolve an explicit `goalId` even when the first page omits that goal. Show its details above the list on small screens and explain why no row is highlighted. Only list summaries supply the evidence count, so omit the count for a goal outside the page. A missing or inaccessible goal must never select another goal automatically. See the [pagination and return tests](../../frontend/e2e/goals.spec.ts).

## Today and goal selection

`/today?goalId=…` follows the selected goal. Direct entry at `/today` uses the first active goal returned by UC01. Without an active goal, offer goal creation or resumption. An explicitly selected paused or closed goal leads to its status without reading its plan. Keep the goals page as the default after sign-in.

Read the current UC05 plan across pages. Prefer work in progress, then planned steps, paused steps and finally blockers. Choose the lowest position within a state. Completed and skipped steps stay out of the suggestion. Display the existing estimate and output criteria. This is a local suggestion with no due date, inferred progress, scheduling or automatic writes.

The **Đổi mục tiêu** sheet on Today, Plan and Evidence loads one page at a time. Switching opens the same route with the new goal ID, clearing unrelated filters and cursors. See the [browser tests](../../frontend/e2e/today.spec.ts).

## Account

The avatar, name and chevron form one button with a minimum height of 44 CSS pixels. The [phone layout](previews/account-mobile.png) opens a bottom sheet. The [desktop layout](previews/account-desktop.png) is a centered dialog. Opening it preserves the current route and pending work. Escape, outside click and the close button discard unsaved profile edits and restore focus.

The [UC00 contract](../../contracts/uc00-accounts/README.md) maps profile editing to D11.02 and confirmation to D13.07. Show the name and roles from the current session. Save only a changed, nonblank display name. Refresh the header from the returned session. A failed save preserves the draft for retry. Keep **Đăng xuất** separate from the save action inside the panel. Block duplicate actions while a request is pending.

Review [account stories](../../frontend/src/features/account/account-panel.stories.tsx) and [touch and keyboard checks](../../frontend/e2e/account.spec.ts). The panel placement is a frontend design proposal. The live Figma prototype interaction has not been verified.

## Review

The [first-session test](../../frontend/e2e/first-session.spec.ts) follows the worked example in the production build with the local mock API. It starts with empty browser storage and an empty workspace, signs in with a synthetic account, creates a goal, attaches a published criterion, saves evidence, adds a manual step, reloads and signs out. Set `REVIEW_UI=1` when running this test to save review screenshots in Playwright's test output. This checks UI behavior. Email delivery and live account data require separate verification.

Run the first-session test with `REVIEW_UI=1` to refresh the scrolling walkthrough on [mobile](previews/guide.png) and [desktop](previews/guidewide.png), and Today on [mobile](previews/today.png) and [desktop](previews/todaywide.png). These previews use synthetic data.

Open the [walkthrough stories](../../frontend/src/features/guide/guide.stories.tsx) and [mobile navigation stories](../../frontend/src/app/layouts/navigation.stories.tsx) in Storybook. Use a phone viewport for the bottom bar. Check [browser scenarios](../../frontend/e2e/navigation.spec.ts) for keyboard dismissal, return focus, active destinations and access from an empty workspace.
