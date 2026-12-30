---
type: "Design"
title: "Workspace enhancements"
description: "Lower-priority navigation, browser branding and goal readability improvements."
tags: ["frontend", "UC01", "UC08a", "NFR05"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-30T06:00:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"NAV","resource":"/docs/frontend/navigation.md","title":"Workspace navigation"}]
---

# Workspace enhancements

The existing AI Next Step plan takes priority over these enhancements. The workspace follows the [Today selection rules](navigation.md#today-and-goal-selection) for practice suggestions.

- Use the orange Eterate mark as the browser tab icon on public and signed-in pages.
- Keep the header and desktop sidebar visible during page scroll. Allow independent navigation scrolling on short screens.
- Open goal search from the header or with Ctrl+K or Command+K. Selecting a match opens its details. Escape dismisses search.
- Follow the [sidebar](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=13-77897) and the [compact calendar](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=13-77895). Keep the brand and account row visible. The middle scrolls only when space runs out.
- **Tuần này** uses local Monday–Sunday weeks. Arrows move by seven days. Select a day to see its reviews. Dots mark scheduled days. With reminders enabled, an empty future date can prefill the review form for the selected or first active goal. Saving requires the existing confirmation flow. With reminders disabled, today's card opens the next practice action.
- Scroll colors and width are theme variables in [workspace-navigation.css](../../frontend/src/styles/workspace-navigation.css). Dialog bodies reserve scroll space so adding content keeps the text and controls aligned. High-contrast mode uses the system scrollbar.
- Open the existing account controls from **Cài đặt** in desktop navigation and the mobile menu.
- Clamp the **Hôm nay** action heading to three lines and plan list entries to two. Carry the complete task text through selection, practice, editing and storage. Check the [long task case](../../frontend/e2e/today.spec.ts) at desktop and phone widths.
- On **Mục tiêu**, check the first-use heading, instructions and guide link against their actual background at phone and desktop widths. Keep the filtered empty message distinct.

The [calendar tests](../../frontend/e2e/extended.spec.ts) cover week boundaries, keyboard selection and the unsaved date preset. The [assessment dialog tests](../../frontend/e2e/assessment-layout.spec.ts) compare the same dialog's outer and inner widths before and after overflow. The [workspace test](../../frontend/e2e/goals.spec.ts) checks independent sidebar scroll and fixed controls.

These UI changes use existing contracts and leave the report baseline in place. Verify with synthetic workspace data and the [frontend checks](../../frontend/README.md).
