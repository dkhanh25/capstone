import { create } from 'zustand'
export const useWorkspace = create<{ goalId?: string; select: (goalId?: string) => void }>(
  (set) => ({ select: (goalId) => set({ goalId }) }),
)
