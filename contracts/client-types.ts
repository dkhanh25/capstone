import type { TransitionAction } from './generated/uc05-actions'
import type { SaveReminder } from './generated/uc08a-reminders'
import type { CreateExport } from './generated/uc09-exports'
import type { CreateDecision } from './generated/uc03-mapping'
import type { ConfirmDeletion, DeletionTarget } from './generated/uc09-deletions'
import type { FeedbackInput } from './generated/uc05-progress'

// A widened generated type makes the matching @ts-expect-error fail the build.
// @ts-expect-error blocked steps need an explanation
const block: TransitionAction = { event: 'block' }
// @ts-expect-error completion needs an inline or previously saved result
const complete: TransitionAction = { event: 'complete' }
// @ts-expect-error an empty result cannot complete a step
const empty: TransitionAction = { event: 'complete', result: {} }
// @ts-expect-error enabled reminders require a local time
const reminder: SaveReminder = { state: 'enabled', localDueAt: null, timezone: 'UTC', emailOptIn: false }
// @ts-expect-error goal exports need the goal ID
const goal: CreateExport = { scope: 'goal' }
// @ts-expect-error corrections require an exact target
const mapping: CreateDecision = { choice: 'correct', correction: null, expectedDecisionId: null, reason: null }
// @ts-expect-error withdrawal removes the reason
const feedback: FeedbackInput = { suggestionVersionId: 'sv1', expectedFeedbackId: 'fb1', rating: 'withdrawn', reason: 'old' }
// @ts-expect-error evidence deletion requires an explicit target
const target: DeletionTarget = { scope: 'evidence' }
// @ts-expect-error confirmation requires literal true
const confirm: ConfirmDeletion = { previewId: 'dp1', confirmed: false }
