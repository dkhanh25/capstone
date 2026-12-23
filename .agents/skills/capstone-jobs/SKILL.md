---
name: "capstone-jobs"
description: "Durable background jobs and inference runs: admission, 202 responses, polling, cancel, claim, lease, retry, deadline, budget, and export, purge or email jobs. Use when touching the job table, inference_run, the worker loop or the model adapter."
---

# capstone-jobs

Follow [Durable jobs and inference admission](../../../docs/backend/jobs.md) and the [assessment contract](../../../contracts/assessment/README.md).

- Admission commits receipt, run, scope, reservation and job together, or nothing.
- Claim in a short transaction and commit before the provider call.
- Finalize only with the current claim generation, a live lease, a deadline in the future, a pending run, valid ownership and no deletion marker.
- Develop against the fake adapter. Do not call a paid provider or send real evidence without explicit approval.
- Khánh leads the first processing loop. Raise a change to the job table or fixture with them instead of changing the seam alone.

## On Antigravity

Follow [Antigravity orchestration](../../../docs/governance/antigravity-orchestration.md). Hand back before calling a paid provider or changing the job table or fixture.
