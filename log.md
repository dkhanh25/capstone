# Knowledge update log

## 2026-11-09

- Consolidated the active report in [main.tex](report/main.tex). Added the 1.1 demo rubric, quality acceptance, workflow modeling and inference checks. Kept historical sources and 1.0 appendices for reference. Removed duplicate LaTeX fragments, consolidated report guidance and retired numbered redirects using the [migration map](docs/governance/migration-map.json).

## 2026-11-07

- Adopted working prototype scope 1.1 under D13; simplified the Vietnamese report and preserved 1.0 appendices outside the default build. Added a proposed grounded inference module, reusable inputs and separate quality/reuse experiments; no implementation or measurements claimed.


## 2026-11-01

- **LaTeX report authoring**: Populated the requirement chapter and five appendices in Vietnamese with all 110 ACs (71 FR + 39 NFR), the eight-competency/24-condition rubric, 16 scenario groups, traceability, research forms and retention/business hypotheses. Added 24 bibliography entries, repeated-header multipage tables, internal links and a native TikZ use-case figure; main.tex remains the compilation entry point and chapters 02–09 remain placeholders. Static reference/AC checks passed; the app compiler failed to start with access denied/no TeX Live, so no PDF success or visual QA is claimed.
- **Requirements baseline 1.0**: Completed all 16 FR dispositions (13 MVP, 3 deferred), specified nine MVP NFR including new NFR09, and assigned stable ACs. Added [working baseline](docs/requirements/baseline-v1.md), [Backend rubric](docs/domain/backend-rubric-v1.md), [acceptance catalog](docs/research/acceptance-v1.md), D12 and finalization/source record. Synchronized scope, questions, conceptual contracts, diagrams and Vietnamese report/traceability. Specification readiness is separate from human approval and measured validation; no application stack, architecture or LaTeX implementation was selected.
- **Document verification for baseline 1.0**: Checked 53 changed files, metadata on 43 concepts, 398 local links, 37 unique canonical FR/NFR/D IDs, all 110 AC definitions (101 MVP), and coverage across 16 scenario groups. PlantUML declarations/associations are consistent. These are structural checks only; no application tests, participant research, diagram render or PDF compilation was performed.

- **Elicitation refinement**: Recorded user direction in D11 and the [research source record](docs/references/elicitation-2026-11-01.md); narrowed discovery to internship preparation and qualified reflective outcomes. Added the [Vietnamese level/continued-use proposal](report/research/phan-muc-va-duy-tri-su-dung.md), refined FR03/06/08/09/13, and proposed FR16 for no-upload continuation and re-entry. Detailed mechanisms remain proposed; no retention, proficiency or business outcome was measured.

## 2026-10-18

- **Elicitation preparation**: Added a [Vietnamese ideation worksheet](report/research/ideation-va-khoang-trong.md) with draftable report content, gaps linked to Q01–Q12, an explicitly hypothetical evidence-to-plan scenario, and initial discussion prompts. Linked it from the report and research index; no FR/NFR priorities, approvals, or research results changed.

- **Simplification**: Removed custom terminal helpers and their tests; retained prompt-based project skills, shared instructions and direct Markdown maintenance. No local runtime is required.

- **Team workflow**: Added [portable team setup](docs/governance/team-setup.md), shared rules, five task playbooks, five open Agent Skills entry points, for scoped work, knowledge, requirements, report writing and handoffs. The assistant interface tree has its own schema, separate from OKF concepts.

- **Migration**: Adopted the [OKF project profile](docs/governance/project-profile.md); retained English technical and Vietnamese report content in one bundle.
- **Structure**: Split the requirement baseline into 15 functional and 8 quality records, and project decisions into D01–D10; retained old-path redirects.
- **Maintenance**: Added [contributor guidance](docs/governance/contributing.md), [templates](docs/governance/templates/index.md). All migrated concepts await content review and ownership assignment.
- **Earlier cleanup**: Removed old-project report content and 55 obsolete images; preserved a commented LaTeX skeleton and school logo.
