import { snapshot } from '../handlers/assessments'
import { type Config, createDb } from './create-db'

export function createDemoDb(settings: Partial<Config> = {}) {
  const db = createDb(settings)
  const goal = db.goals[0]?.goal
  const source = db.evidence[0]?.items[0]
  const pin = goal?.criteria.find((c) => c.role === 'target')
  if (goal && source && pin && db.settings.dataset === 'normal') {
    const shared = { sourceRef: null, referenceUrl: null, observedAt: null }
    const table = {
      ...shared,
      title: 'Bảng phân vùng tương đương',
      contribution: 'Phân loại đầu vào và chọn giá trị đại diện.',
      revisionId: 'demo-table-v2',
      revisionNo: 2,
      createdAt: '2026-12-15T09:00:00Z',
      text: 'Số lần thử hợp lệ nằm trong khoảng 1–5.\nDưới biên: 0. Trong khoảng: 1, 3, 5. Trên biên: 6.',
    }
    db.evidence.push(
      {
        id: 'demo-table',
        goalId: goal.id,
        sourceKind: 'coursework',
        inUse: false,
        etag: '"demo-table-v2"',
        items: [
          table,
          {
            ...table,
            revisionId: 'demo-table-v1',
            revisionNo: 1,
            createdAt: '2026-12-14T09:00:00Z',
            text: 'Số lần thử hợp lệ nằm trong khoảng 1–5.',
          },
        ],
      },
      {
        id: 'demo-reflection',
        goalId: goal.id,
        sourceKind: 'reflection',
        inUse: false,
        etag: '"demo-reflection-v1"',
        items: [
          {
            ...shared,
            title: 'Ghi chú sau buổi review',
            contribution: 'Ghi lại suy nghĩ của mình.',
            revisionId: 'demo-reflection-v1',
            revisionNo: 1,
            createdAt: '2026-12-13T09:00:00Z',
            text: 'Mình đã giải thích được lỗi “lệch một đơn vị”. Lần tới cần chỉ rõ trường hợp mà phép thử hiện tại không bao quát.',
          },
        ],
      },
    )
    const row = db.goals[0]
    if (row) row.evidenceCount = db.evidence.filter((e) => e.goalId === goal.id).length
    const id = 'demo-assessment'
    const created = Date.now() - 86400000
    const scope = {
      goalRevisionId: goal.revisionId,
      evidenceRevisionIds: [source.revisionId],
      criterionVersionIds: [pin.criterionVersionId],
      mappingDecisionIds: [],
    }
    db.runs.set(id, {
      created,
      deadlineAt: new Date(created + 120000).toISOString(),
      outcome: 'partial',
      goalId: goal.id,
      evidenceRevisionIds: scope.evidenceRevisionIds,
      snapshot: { ...snapshot(db, goal, scope, id), createdAt: new Date(created).toISOString() },
    })
  }
  return db
}
