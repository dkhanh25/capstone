# Knowledge update log

## 2026-12-29

- Finished the code of M6 (BE-25 to BE-28), 59 of 69 operations in total: a learner records a review without new evidence, reads the history of a goal, keeps drafts on the server and resumes with the open step and a next action. None of it calls a model. Nam chose server-side drafts (DEC-10). The rules for linking plan changes to reviews, comparing assessments and suggesting the next action are in [uc06-reviews](contracts/uc06-reviews/README.md) and need review (DEC-23).
- Fixed two tests that depended on their order after the first deployment of M7 failed on CI. The shared clock is now reset before every test.
- Fixed a rare race in reading a run: when the result was committed between two reads, the answer said `pending` and still carried the result, which the contract forbids.

- Finished the code of M7 (BE-29, BE-30, BE-33), 53 of 66 operations in total: a learner writes, revises, lists and archives private criteria and uses them in a goal and an assessment, and an operator can reopen a draft and read the publication history. Four operations are new in [uc07-catalog](contracts/uc07-catalog/README.md) and [uc11-personal-criteria](contracts/uc11-personal-criteria/README.md) and still need review (DEC-22). The screens for the list and the archive do not exist yet, and the quality of assessments on private criteria has not been tried with a live model.
- Went through the main flow on the live site with synthetic data after SWE-TST-01 was published: goal, evidence, assessment, priority, step, revised evidence and a second assessment. The first assessment found the one missing condition and the second found none. Editing the evidence marked the first result for review. Mapping, suggestions and step edits have no enabled screen, so they remain untried there.

## 2026-12-28

- Finished the code of M5 (BE-23, BE-24), 46 of 62 operations in total: a plan run suggests one step for the current priority or a changed version of an open step, and the owner edits, saves, ignores or rates it. The plan never changes by itself. [RP20](report/research/rp20-next-step-instruction.md) holds the research, the five decisions Nam approved, the instruction and the trials. Its main rule is that a suggestion never gives away what the condition asks for, because a copied answer would make the next assessment meaningless. In 47 checks no copied suggestion was judged as supported, but reading the texts showed partial hints in two critical cases, one of which remains when the learner demands the answer.
- Finished the code of M4 (BE-21, BE-22), 44 of 61 operations in total: a mapping run proposes passages per condition, the owner confirms, corrects or rejects each one, and an assessment honors the rejections. [RP19](report/research/rp19-mapping-instruction.md) holds the research, the approved instruction and the trials: precision 1.00 and recall 0.94 on 26 synthetic cases, no wrong link in a critical case. Evidence is now split by sentence for assessments too (`assessment-v2`). The rerun of 51 changed cases, including all 30 critical ones, gave no false support. Helium has not been tried on mapping. All 695 backend tests pass.
- Finished the code of M3 (BE-17 to BE-20): an owner can edit, split and reorder steps, change their state, record results and rank priorities, 42 of 61 operations in total. Four operations are new in [uc04](contracts/uc04/README.md) and [uc05-actions](contracts/uc05-actions/README.md), shaped after D33, D34 and DEC-14, and still need review by Nam and Khánh (DEC-19). Every state change is stored for the later history. All 638 backend tests and 75 frontend unit tests pass. The new screens and mocks do not exist yet. Nam asked to work by milestone instead of around the defense date.
- Connected live models for BE-40: DeepSeek V4.1 Flash with Gemini Helium as the backup, off by default. In a local trial a real run finished in 41 seconds, and in 51 seconds with a broken primary key. All 537 tests pass. BE-31, BE-32 and BE-40 are deployed, Nam entered the keys on the VM, and Khánh has the operator role to review the five criteria. No criterion is published yet, so no real run has happened on the live site.
- Compared five models on the trial cases. DeepSeek V4.1 Flash on AMD Token Lab judged 270 of 273 conditions correctly with no false support, usually within a minute. Nam chose it for the defense on 2027-01-05.
- Finished BE-31 and BE-32: operators can create, version, edit, review, publish and retire shared criteria, 35 of 57 operations in total. A review covers only the exact text it was made for, and publishing needs every field. [publish.py](catalog/publish.py) lets the real reviewer read and publish the five drafts. 
- Drafted the first five shared criteria in [catalog](catalog/README.md) from primary sources, with wording rules, 53 synthetic trial cases and a review sheet in [RP18](report/research/rp18-catalog-criteria.md). Trials on Flash-Lite and Hydrogen exposed two ambiguous conditions, now reworded. Hydrogen judged the 16 cases it answered correctly but often took longer than the 120-second deadline. Nobody has reviewed the drafts and none is published. DEC-13 now covers all five.
- Updated the status tables after Khánh added the account screens, enabled assessments and planning in production builds, prepared the remaining screens behind switches and wrote the Gemini request and response conversion.

## 2026-12-26

- Finished BE-16, which completes the backend of M2: an owner can reset a forgotten password through a single-use email link that lasts 15 minutes, and the reset ends every session. BE-47 is done too: Nam entered the Gmail account on the VM and a real verification email was sent. The frontend still needs the register, verify, sign-in and reset pages. All 483 tests pass.
- Checked every status against the code and the live site. Added [progress per requirement](report/requirement-traceability.md#tiến-độ-hiện-thực), which settles the implementation column left open since 2026-12-25, marked BE-42 done and corrected the root README. The live site still hides assessments and planning behind build flags and has no published criterion, so the [next steps](docs/project/tickets.md#thứ-tự-làm-tiếp) start with the catalog operator tickets. Nam has not approved that order yet.
- Nam provisionally chose Gemini 4 Hydrogen for the demo with Helium as the fallback, after small trials of free models. Results are in [RP17](report/research/rp17-assessment-instruction.md). The full 40 cases must run on Hydrogen before BE-40 connects it.
- Finished BE-11b and BE-13, which completes the backend of M1: a step can be saved from the chosen priority and keeps that source, and an end-to-end test covers goal to saved step plus restart, edited evidence, model timeout and another learner. All 467 tests pass. Analysis results stay simulated until BE-40.
- Tried GLM-5.4 on FPT's free tier with the approved instruction. Seven cases were answered, all correctly, but each took over three minutes because the servers were overloaded. Findings are in [RP17](report/research/rp17-assessment-instruction.md); the 40-case comparison is still open.
- Finished BE-09 and BE-10 on the shared M1 branch: an owner can read the gaps of an assessment, each with its kind, citations and currentness, and choose one as the current priority without changing the plan. Two tabs cannot overwrite each other's choice.
- Finished BE-08 and BE-12 on the shared M1 branch: an owner can cancel a pending run, which competes with completion for the job row, and can record a dispute without changing the assessment. The worker now also sends the criterion's context to the model, as the trial cases do.

## 2026-12-25

- Finished KH-01 on the shared M1 branch: a worker claims each run, asks a simulated model once per criterion, checks the answers and stores at most one assessment. It survives restarts, retries a busy model and respects the 120-second deadline. Runs are limited to 5 evidence revisions, 20,000 characters and 6 criteria. All 401 tests pass. Results stay simulated until BE-40.
- Nam approved the assessment instruction and five decisions in [RP17](report/research/rp17-assessment-instruction.md), and asked for replies in the learner's language. The instruction was changed and tried again on Flash-Lite.
- Drafted the assessment system instruction with sources, 39 synthetic trial cases and a runner in [RP17](report/research/rp17-assessment-instruction.md). Four drafts were tried on Gemini 3.5 Flash-Lite. The fourth meets three of its four thresholds; one critical case is still wrongly supported. Helium judged that case correctly but slowly.
- Finished BE-07 on the shared M1 branch: store one assessment per run with a result per criterion, read them newest first, and mark results stale when evidence or the goal's scope changes. Evidence now reports `inUse`. All 368 tests pass. Nothing calls the storage yet; that is KH-01, whose model instructions must be researched and approved by Nam first.
- Prepared BE-47: production sends through Gmail with required encryption, and `setup.sh mail` stores the app password on the VM after a test email. No real email has been sent yet; Nam still has to enter the account.
- Finished BE-46 and BE-15: registration with email verification, sign-in, sign-out, session limits, display name and the operator role. Mail goes to a local inbox in development. Production has no mail server until BE-47, so nobody can finish registering there yet. All 339 tests pass.
- The frontend is deployed at `https://eterate.dpdns.org` next to the backend. Its first release shows only the signed-out state.
- Finished BE-06: admit an assessment run and read its status, with the run, budget and job tables. A run reads as timed out from its deadline on. No worker exists yet, so until KH-01 every run times out. Mapping runs wait for BE-21, and the input size per run still needs a limit before a real provider. All 284 tests pass. The implementation column in the traceability view still needs syncing.
- Finished BE-11a: append a manual step and read the current plan, without any assessment. Each append writes a new plan revision, and `goal_workspace` holds the current plan pointer so the goal's tag does not change. Saving a step from a priority (BE-11b) is still open. All 248 tests pass. The implementation column in the traceability view still needs syncing.
- Finished BE-05: list, save and revise evidence, reflections and reported opinions, plus reading revisions. Evidence text is stored exactly as submitted and links are never fetched. The goal list now counts evidence. `inUse` stays false and marking old assessments stale waits for BE-07. All 211 tests pass. The implementation column in the traceability view still needs syncing.
- Finished BE-04: the five goal operations, the goal tables and a minimal `account` table. It sets the pattern for revisions, `If-Match`, `PATCH` fields and owner-scoped lists. All 125 tests pass. The [persistence](docs/backend/persistence.md) and [API slice](docs/backend/api-slice.md) guides now describe locking the head row, which replaces the deferred pointer key. The implementation column in the traceability view still needs syncing.
- Finished BE-03: `GET /catalog/criteria`, the criterion tables and a development-only SWE-TST-02 seed marked as unreviewed. Production starts with an empty catalog. Also added cursor paging and strict JSON reading for later tickets. All 64 tests pass. The implementation column in the traceability view still needs syncing.
- Added the [M1 plan](docs/project/m1-plan.md). Nam took over the job worker (KH-01) from Khánh and settled how evidence text is normalized for citations; Khánh still has to be told.
- The backend scaffold runs at `https://eterate.dpdns.org/api/v1` with PostgreSQL on Neon, deployed by GitHub Actions. BE-02 is done; BE-42 still needs the frontend.
- The first deployment stopped before reaching the VM, because the image job downloaded Java from the Adoptium API, which is offline after a security incident. The image now uses the jar the tests produced and a Java base image pinned to a digest from October 2026.
- Finished BE-45: the backend now returns `403 forbidden` and the bearer challenge from D36, and all 35 tests pass. Added the [backend workflow](.github/workflows/backend.yml) for BE-02; its first run on GitHub is pending. Started BE-42 with an image, Compose file, restricted deploy script, nginx configuration and workflow in [deploy](deploy/README.md), tested end to end in a local container and installed on the VM. No version is running there yet. The domain `eterate.dpdns.org` points to the VM and serves HTTPS.
- Recorded [D40](docs/decisions/d40.md): the demo runs on an Oracle Cloud A1 VM instead of Render Free, with PostgreSQL on Neon Free and rules that let Neon sleep. The production profile now uses a pool of 5 that closes idle connections after 2 minutes. Updated BE-06, BE-42, BE-47, the job and configuration guides and the email direction in D39. The report still describes Render Free.
- Recorded Nam's review in [D39](docs/decisions/d39.md): approved D36–D38, settled DEC-6, 8, 9 and 16, and updated the affected contracts, fixtures, backend guides and RP11. DEC-15 adds `PATCH /accounts/current`, the 57th operation. DEC-14 limits priority ranking to gaps. DEC-13 and 17 and draft storage stay open. No application code changed.
- Compared D35–D38 and the 56 contracts with the earlier proposals in the new [decision review tracker](docs/project/dec-review.md), and updated [backend tickets](docs/project/tickets.md) with BE-45 to BE-47 and DEC-13 to DEC-17. One backend test fails on `main` because the contracts renamed an error code; no code changed here.

## 2026-12-24

- Noted the demo provider direction in [BE-40 and BE-41](docs/project/tickets.md): Gemini API free tier with synthetic data only, plus observed quotas and why evaluation needs a paid tier. Chosen by Nam, pending agreement with Khánh. The primary and fallback models still wait for evaluation under RP13.

## 2026-12-23

- Added [backend tickets](docs/project/tickets.md): 45 tickets and 12 open decisions derived from RP04, RP10, RP13, the contracts and PENDING. Order and size are proposals. No requirement, contract or code changed.
- Synced the seven backend skills (`capstone-domain`, `capstone-backend`, `capstone-contract`, `capstone-api`, `capstone-db`, `capstone-jobs`, `capstone-be-test`) into `.agents/skills/`, added an "On Antigravity" pointer to all 12 `.agents/skills/*/SKILL.md` entries, and created [Antigravity orchestration](docs/governance/antigravity-orchestration.md). Left `.claude/skills/` unchanged and updated skill-location docs ([team setup](docs/governance/team-setup.md), [backend index](docs/backend/index.md), [governance index](docs/governance/index.md), [AGENTS.md](AGENTS.md)). No application code changed.

## 2026-12-22

- Added eight [proposed contract folders](contracts/README.md) covering 29 operations, after comparing the desktop Figma text with FR, RP10, state tables and sequences. [PENDING](contracts/PENDING.md) lists the 17 operations left unwritten, UI needs without an endpoint and UI/docs differences. Fixtures were checked against their schemas; no application code exists or was run.
- Added [the backend guide](docs/backend/index.md) and Claude Code entry points under `.claude/skills/`. The conventions adapt a contributor-supplied Spring Boot convention to D32–D34; versions, base package and job state names are proposals pending review. Patterns were tried in a throwaway build; no application source was added. [Specification gaps](docs/backend/domain-map.md#specification-gaps-found-while-mapping) found while mapping remain open.

## 2026-12-10

- Prepared [RP04](report/research/rp04-functional-requirements.md) and [D20 proposal](docs/decisions/d20.md): 16 explicit FR dispositions, 15 included proposals/82 AC and FR14 excluded with three scope-boundary checks. Multiple goals, bounded owner-entered reflections/external opinions, private criteria and in-app/optional email require user review; no automatic approval inferred from RP03.
- Rewrote canonical FR01–FR16 with actors, needs, trigger/input/output, approved BR links, preliminary UC links, external source basis and observable ACs. Preserved all pre-edit records verbatim in [history](docs/requirements/history/index.md), including earlier uncommitted text. Old baseline/AT/NFR numerical assumptions are explicitly historical or pending the proper milestone.
- Added current functional [traceability](report/requirement-traceability.md) and [verification groups](docs/research/functional-verification-plan.md), preserving the previous traceability view. Updated main.tex with the full Vietnamese disposition and AC text, source citations and explicit pending-review state. No compilation, application tests, model execution, recruitment or new image was performed.
- Source verification: 633 local links and metadata/source paths resolve; canonical IDs are unique; all 16 FR dispositions, 82 EN/VI/report ACs, three FR14 boundary checks, 13 preliminary UC IDs and 16 verification groups are consistent. Sixteen previous FR records and the former traceability view are preserved. All 20 external bibliography entries are cited; TeX labels/braces/environments/standalone structure and cover/logo preservation pass static checks. No compiled/visual, semantic-model or application validation is claimed; temporary authoring files were removed.

## 2026-12-09

- [D19](docs/decisions/d19.md) records explicit RP03 approval. Marked the review view, canonical actors/permissions/T01–T14/BR01–BR16 contract and coverage item C03 reviewed; synchronized report wording and current entry points. RP04 is next for FR01–FR16 disposition/acceptance. Conditional roles and unresolved detailed choices remain open; no implementation, new image or LaTeX compilation performed.

- [D18](docs/decisions/d18.md) records RP02/direction B approval and the obligation to complete every committed requirement/design/appropriate diagram independently from implementation progress. Marked RP02 reviewed and moved the work queue to RP03.
- Added [canonical RP03 actor/domain contracts](docs/domain/behavior-contracts.md), [Vietnamese review](report/research/rp03-actors-domain-rules.md) and [source ledger](docs/references/rp03-domain-and-authorization-evidence.md). Actor/resource permissions, T01–T14, BR01–BR16 and lifecycle/change effects remain proposed; historical FR/NFR assumptions are not reinstated.
- Added [documentation completeness register](docs/project/report-completeness.md) for 19 artifact groups, including UC/activity/sequence/domain/state, architecture/data/API/inference/UI and test/deployment designs. Headings, old concept tables and interaction prose are not counted as completed diagrams.
- Integrated draft RP03 material and an embedded TikZ actor-context diagram in main.tex. No external image upload, LaTeX compilation/rendering, toolchain installation, implementation or empirical validation was performed.
- Source verification: 463 local links and metadata/source paths resolve; decision IDs are unique; T01–T14, BR01–BR16 and C01–C19 are complete/unique. All 19 external bibliography entries are cited; labels, braces, environments, standalone dependencies and context-diagram node declarations pass static checks. Cover/logo/front matter preserved; RP02 marked reviewed and RP03 pending; diff whitespace passed. No compiled/visual or application validation claimed.



- [D17](docs/decisions/d17.md) records explicit RP01 approval and the request for RP02 developability/complexity analysis. Marked the context/problem narrative reviewed and preserved it in main.tex; RP02 proposals are not implicitly accepted.
- Added [RP02 review](report/research/rp02-related-solutions-feasibility.md): four related-solution groups, common-task fixture and observable outputs, FR01–FR16 coverage inventory, qualitative complexity, bounded-automation options and feasibility gates. Added [primary-source ledger](docs/references/rp02-related-solutions-evidence.md), distinguishing documentation from hands-on benchmarking and local engineering judgment from source findings.
- Updated current entry points and marked the old functional-index/domain model assumptions historical pending refinement. Integrated draft related-work/objective/feasibility prose in the standalone report. No implementation, participant study, model benchmark, external image, LaTeX compilation/rendering or toolchain installation performed.
- Source verification: 417 local links and metadata/source paths resolve; canonical decision IDs are unique; all 16 external bibliography entries are cited; LaTeX labels, environments, braces and standalone dependencies pass static checks. Approved RP01 paragraphs and user cover/logo/front matter are preserved; RP02 remains pending review. Diff whitespace check passed. No compilation or application tests were run.

## 2026-12-06

- Pair review: [D16](docs/decisions/d16.md) records RP00 acceptance with domain-only SWE framing and source-only LaTeX editing. Removed contextual career/skill examples from current framing, retained generic workflow scenarios and left detailed FR/NFR specification open.
- Added [RP01 context/problem draft](report/research/rp01-context-problem.md) for review and [a source recheck/pattern ledger](docs/references/rp01-context-and-continuity-evidence.md): Panadero, Harkin, Gollwitzer, Duolingo streak/flexibility patterns and Yancey–Settles KDD notification research. Recorded accessible locators and transfer limits; no local efficacy or participant findings inferred.
- Integrated accepted charter and sourced continuation principles into main.tex; RP01 wording is a working draft awaiting review. No LaTeX compilation/rendering, toolchain installation/download or new external image was performed; the user compiles in Prism.
- Source verification: checked 361 local links, metadata/local source paths, unique decision IDs, 11 cited external bibliography entries, LaTeX labels/environments/braces and standalone dependencies, preserved cover/logo/front matter, domain-only framing in RP00/Chapter 1 and clean diff whitespace. These checks establish source consistency, not successful compilation, visual layout or product effectiveness.



- RP00: recorded [D15](docs/decisions/d15.md), generalizing the audience to SWE learners including working engineers and treating Backend internship/DSA as scenarios. Added [the Vietnamese charter for review](report/research/rp00-product-charter.md), proposed context-sensitive next actions, result-linked feedback and re-entry, with explicit hypotheses and no retention/skill-gain guarantee.
- Inspected three research sources and two official assistant references, retained claim locators/limits in [the RP00 evidence ledger](docs/references/rp00-personalization-evidence.md), and re-read relevant historical user messages. Updated current entry points, marked six affected FR records for refinement, and synchronized only confirmed direction and sourced foundations in main.tex. Detailed mechanisms and RP00 completion await user review.
- RP00 verification: desktop LaTeX compilation succeeded. Checked 338 local links in changed documents, JSON-style metadata fields/local source paths, unique decision IDs, standalone TeX dependencies, eight chapters, nine cited external bibliography entries, labels/environments and diff whitespace. No application tests or user study was performed; no exported PDF was available for visual inspection.

- Recorded [D14](docs/decisions/d14.md): one complete standalone report, incremental delivery slices, top-down requirements/design preparation and external academic evidence. D13 is superseded as final-scope/report authority; earlier requirements, targets and inference designs remain explicit review inputs.
- Preserved the user-supplied 152-page report unchanged in [reference sources](report/sources/examples/index.md), verified its SHA-256, inspected the contents and representative requirement/design pages, and wrote a page-located structural guide. Its stack, business and bibliography were not adopted.
- Added [RP00–RP16 execution plan](report/execution-plan.md), dependencies, deliverables, decisions and exit conditions. Restructured the existing standalone main.tex into eight full-report chapters while preserving user-edited cover/embedded assets; no implementation or evaluation results created.
- Removed internal baseline/rubric bibliography citations from main.tex and added an [academic reference policy and initial citation audit](docs/references/academic-reference-policy.md). Synchronized current entry points and explicitly marked historical FR/NFR/traceability gaps pending RP04–RP08; no final scope, provider, architecture or performance gain claimed.
- Verification: desktop LaTeX compilation succeeded after adding Windows font fallbacks while retaining TeX Gyre where available. Checked eight chapters, 17 preparation milestones, four external citation keys, 242 local Markdown links, metadata/source paths, unique LaTeX labels and environment structure, unchanged cover/logo/front matter, source-copy hash and clean diff whitespace. Compilation returned no exported PDF, so no visual review of the revised report is claimed.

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


## 2026-12-12 — RP04 approval and RP05 catalog/rubric draft

Recorded D21 and accepted functional scope without changing AC text. Added D22 proposal, a general SWE content contract, nine-source locator ledger, one fully worked criterion, twenty-three additional task candidates and twelve authored synthetic interpretation cases. Updated main.tex, indices, traceability and coverage states; older role-specific rubric retained as historical. No model runs, independent annotations, catalog publication, application tests, TeX compilation/rendering or external image assets.

Source verification: 111 metadata-bearing Markdown files parsed; 814 local links resolved after URL decoding; 24 bibliography entries all cited; 82 functional AC bodies unchanged; 24 candidate tasks and 12 synthetic cases counted. TeX braces/environments and explicit references checked, cover unchanged against tracked source. These are source checks only; no PDF layout or runtime validation.


## 2026-12-12 — RP06 quality specification

Recorded D23 approval and D24 proposed quality trade-offs. Replaced all nine canonical NFRs, preserving full pre-edit text in requirements/history. Added 42 AC, W1/W2/WL/QE measurement definitions, VQ01–VQ09, source locators, full Vietnamese review and main.tex content with external citations. Updated traceability/current-work/coverage pointers. No provider/architecture purchase or implementation selected; no model run, participants, benchmark, restore or TeX compile/render; no external image assets.

Source verification: 116 metadata-bearing Markdown files parsed; 810 local links resolved; all 42 NFR ACs match canonical English, Vietnamese review and TeX render source; 82 approved FR AC paragraphs unchanged; 34 bibliography entries all cited; TeX braces/environments/references checked, standalone source and front matter preserved. All nine old NFR texts retained in the pre-RP06 snapshot. This does not establish runtime quality or PDF layout.


## 2026-12-12 — RP07 use-case specification

Recorded RP06 approval D25 and preserved the approved nine NFR/measurement baseline snapshot. Added twelve UC families, numbered main/alternative/exception flows, four inline TikZ use-case views, shared guards, source locators and complete 82-FR-AC flow mapping. RP07 remains draft. No architecture/provider choice, implementation, runtime tests, TeX compilation/rendering or external image files.

Source checks: 121 metadata-bearing Markdown files parsed and 843 local links resolved; 12 UC families/108 numbered flow steps and all four diagram memberships checked. Every included FR AC maps to a valid step; all 124 approved FR/NFR AC paragraphs remain unchanged. Approved baseline snapshot matches all nine records and measurement contract. All 36 bibliography entries are cited, labels/environments/braces checked, cover/front matter preserved apart from required TikZ shape library. PDF layout and runtime behavior remain unverified; no compilation/rendering performed.


## 2026-12-12 — RP07 approved; RP08 paused for peer review

Recorded D27, accepted D26/RP07 and paused new RP08 generation. Added accepted-decision digest, Vietnamese review entry and portable handoff. Replaced four RP07 use-case TikZ figures with monochrome PNG/SVG plus manifest/renderer; updated Prism asset instructions. No FR/NFR AC text changed, no RP08 activity/sequence/state/domain generation, no TeX compilation. GitHub publication remains to be verified.


## 2026-12-13 — RP08 analysis draft for individual diagram review

- D28 records explicit resumption, superseding D27's temporary pause; D29 isolates four proposed modeling choices.
- Prepared 11 activity, 11 system sequence, 9 state and 4 conceptual-domain views as 35 monochrome PNG/SVG pairs, with editable semantic manifest, generated DOT and pinned local renderer.
- Replaced historical RP08 sketches in main.tex, added eight inspected external notation references and retained all approved FR/NFR AC text. No LaTeX compilation or application/model execution.
- Added individual review cards, state/guard/effect register and element-level 108-step/82-FR-AC mapping; all 42 NFR AC retain explicit unverified graphical/non-graphical obligations. Updated current status/index/traceability; RP08 remains pending user review, RP09 not started.
- Source/image checks passed: 35 PNG and 35 XML SVG, monochrome primitives, model endpoints/guards/coverage, 124 unchanged report AC lines and unchanged canonical FR/NFR versus baseline, 44 cited bibliography entries and local links. Assistant image inspection does not establish human approval or PDF layout; user compiles in Prism.


## 2026-12-13 — Named swimlanes and compiled-report RP08 review (D30)

- Recorded the user's visual-format direction and RP08-only review change. Selected the existing model choices for the complete report under delegated judgment; no advance per-diagram approval gate remains. Later RPs keep paired review.
- Standardized all eleven activity views: full Vietnamese titles/actions, named vertical responsibility lanes, primarily downward orthogonal flow and explicit guards. Retained uninterrupted overviews and generated 37 readable report panels with paired edge-continuation markers; preserved complete UC/AC coverage.
- Updated all four RP08 groups directly in main.tex: 35 logical models, 61 report image panels, 45 actually cited bibliography entries. All 124 approved AC lines and canonical FR/NFR records remain unchanged.
- Prepared a source-only platform upload copy in exports/prism-report: main.tex, 65 referenced PNGs, instructions and SHA-256 manifest. No LaTeX compilation, PDF rendering or application/model evaluation. Drawing standard and evidence distinguish UML concepts from local layout conventions.
- Final source/geometry checks pass for full names/lanes, orthogonal routes, guards attached to their own edges, non-overlapping continuation markers, safe cuts, 108 UC steps and 124 unchanged approved ACs. The upload copy is checked byte-for-byte against current source; platform PDF layout remains for user review.

## 2026-12-17

- [D31](docs/decisions/d31.md) records the user's AD review and defers component sequences until dependencies are agreed. [RP09](report/research/rp09-architecture.md) compares architecture options for pair review using requirement drivers and external sources.

- 2026-12-17: [D32](docs/decisions/d32.md) records explicit RP09 approval. Integrated architecture rationale and the inference baseline into main.tex. RP10 is next and component sequence re-entry follows D31.

- 2026-12-18: [D33](docs/decisions/d33.md) records RP10 approval. Integrated data/API rationale and retained the ERDs in main.tex. Started [RP11 pair review](report/research/rp11-inference.md).

- 2026-12-18: [D34](docs/decisions/d34.md) records explicit RP11 approval. Synchronized the inference design and synthetic walkthrough into main.tex. RP12 is next.
