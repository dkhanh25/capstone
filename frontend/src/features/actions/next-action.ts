import type { Action } from '@/api/generated/uc05-actions'

export function nextAction<T extends Pick<Action, 'state' | 'position'>>(items: T[]) {
  for (const state of ['in_progress', 'planned', 'paused', 'blocked']) {
    const candidate = items
      .filter((item) => item.state === state)
      .sort((a, b) => a.position - b.position)[0]
    if (candidate) return candidate
  }
}
