import type { QueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { type Goal, getGetGoalQueryKey, getGoal } from '@/api/generated/uc01-goals'
import {
  type EvidenceRevision,
  getListEvidenceQueryKey,
  getListEvidenceRevisionsQueryKey,
  listEvidenceRevisions,
} from '@/api/generated/uc02-evidence'

export type SelectedSource = EvidenceRevision & { evidenceId: string }
export type Step = 'sources' | 'criteria' | 'review'

export function sourceError(sources: EvidenceRevision[]) {
  if (!sources.length) return 'Chọn ít nhất một phiên bản minh chứng để tiếp tục.'
  if (sources.length > 5) return 'Chọn tối đa 5 minh chứng.'
  if (sources.reduce((sum, s) => sum + Array.from(s.text).length, 0) > 20000)
    return 'Tổng độ dài vượt quá 20.000 ký tự. Hãy bỏ bớt minh chứng.'
  return ''
}

// Check across pages and filters without silently upgrading a reviewed revision.
export async function checkSelection(
  client: QueryClient,
  goal: Goal,
  sources: SelectedSource[],
  remove: (id: string) => void,
): Promise<{ step: Step; message: string } | undefined> {
  const [current, stale] = await Promise.all([
    getGoal(goal.id),
    Promise.all(
      sources.map(async (source) => {
        try {
          const page = await listEvidenceRevisions(source.evidenceId)
          return page.currentRevisionId !== source.revisionId
        } catch (error) {
          if (isAxiosError(error) && error.response?.status === 404) return true
          throw error
        }
      }),
    ),
  ])
  if (stale.some(Boolean)) {
    sources.forEach((source, index) => {
      if (!stale[index]) return
      remove(source.revisionId)
      void client.invalidateQueries({
        queryKey: getListEvidenceRevisionsQueryKey(source.evidenceId),
      })
    })
    void client.invalidateQueries({ queryKey: getListEvidenceQueryKey(goal.id) })
    return {
      step: 'sources',
      message: 'Đã bỏ bản cũ hoặc không còn khả dụng. Hãy kiểm tra và chọn lại bản mới nhất.',
    }
  }
  if (current.revisionId !== goal.revisionId) {
    client.setQueryData(getGetGoalQueryKey(goal.id), current)
    return {
      step: 'criteria',
      message: 'Mục tiêu đã đổi phiên bản. Hãy kiểm tra lại tiêu chí trước khi gửi.',
    }
  }
}
