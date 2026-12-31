import { expect, it } from 'vitest'
import type { ActionState } from '@/api/generated/uc05-actions'
import { nextAction } from '@/features/actions/next-action'

const item = (state: ActionState, position: number) => ({ state, position })
it('resumes work first and uses plan order within a state', () => {
  const planned = item('planned', 1)
  const started = item('in_progress', 2)
  const steps = [planned, item('in_progress', 3), started]
  expect(nextAction(steps)).toBe(started)
  expect(steps[0]).toBe(planned)
})
it('keeps paused or blocked work visible without reopening finished steps', () => {
  const blocked = item('blocked', 1)
  const paused = item('paused', 2)
  const finished = [item('skipped', 3), item('completed', 4)]
  expect(nextAction([blocked, paused, ...finished])).toBe(paused)
  expect(nextAction([blocked, ...finished])).toBe(blocked)
  expect(nextAction(finished)).toBeUndefined()
  expect(nextAction([])).toBeUndefined()
})
