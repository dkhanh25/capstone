# Prototypes

## RP12 · Eterate

Eterate combines Engineering and Iterate. The [Eterate page in Figma](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-209) contains 12 task groups for each device. The original Mạch proposal remains on Page 1.

- [Desktop flow](https://www.figma.com/proto/aB2HXvPpQ1vvqmj67JH8pi/Untitled?page-id=13%3A181&node-id=13-209&starting-point-node-id=13%3A209&scaling=scale-down&content-scaling=fixed) and [mobile flow](https://www.figma.com/proto/aB2HXvPpQ1vvqmj67JH8pi/Untitled?page-id=13%3A181&node-id=13-321&starting-point-node-id=13%3A321&scaling=scale-down&content-scaling=fixed) start at Hôm nay. Each includes 86 screens and states, counting dialogs, menus and alternate outcomes. The frames measure 1360 × 856 and 390 × 856.
- [Foundations and shared components](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-77783) include color variables, typography, buttons, navigation and the iteration artwork. The [local development plugin](rp12/eterate/figma/manifest.json) can inspect both flows in Figma Desktop. Opening the design or playing the flows requires no plugin.

The Figma prototype uses sample field values. Changing the accent or duration updates the active presentation. Account access, evidence analysis, reminders and data operations are simulated. Use the HTML prototype below to type your own sample answers.

- [Interactive prototype](rp12/eterate/index.html) — Open the local file in a browser. Select a progress segment, adjust the duration with the dial or arrow keys, or use the account menu to change accent colors. Sample data and preferences live in the tab.
- [Desktop and mobile preview](rp12/eterate/preview.png) — The same task at 1360 and 390 CSS pixels.
- [Visual direction and six X references](rp12/eterate/design.html) — Compare accents, open the prototype with the selected color, and follow links to the original posts and archived previews.

Headless Chromium 145 checks covered 28 views or states across 15 widths from 320 to 1920 CSS pixels. At 1280, 390 and 320 pixels, automated interactions covered step selection, dial input, keyboard adjustment, color selection, drafts, evidence revisions, review, scheduling and the simulated account flow. No participant study or connected service was involved.

## RP12 · Mạch (previous proposal)

- [Three layout sketches and product comparisons](rp12/layout-review/sketch.html) — Vietnamese design rationale and links to the public references.
- [Interactive layout proposal](rp12/layout-review/index.html) — Open locally in a browser. The page includes Inter, Lucide icons and their licenses. The proposed learner experience uses in-memory examples. Reloading resets the examples.
- [Desktop and mobile preview](rp12/layout-review/preview.png) — Two views of the same example.
- [Earlier prototype](rp12/index.html) and [Figma layout source](rp12/figma-layout.js) — Preserved for comparison with the [RP12 discussion](../research/rp12-ui-ux.md).

This layout is a review proposal. It does not replace the Figma file or change approved requirements. The prototype illustrates [account access](../../docs/requirements/functional/fr01.md), [continuation](../../docs/requirements/functional/fr16.md), [evidence review](../../docs/requirements/functional/fr05.md) and [editable steps](../../docs/requirements/functional/fr08.md). Authentication, recovery, analysis and reminders are simulated. Use only example data.

Interaction checks in headless Chromium 145 at 1280, 390 and 320 CSS pixels covered time changes, drafts, completion, source review, revisions, goal switching, scheduling, account access and recovery. These checks do not establish [usability with learners](../../docs/requirements/quality/nfr05.md) or production behavior.
