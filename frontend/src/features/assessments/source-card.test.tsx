import { render, screen } from '@testing-library/react'
import { expect, it } from 'vitest'
import { SourceCard } from './source-card'
import type { Source } from './use-sources'

const source: Source = {
  revisionId: 'rev',
  revisionNo: 8,
  title: 'Kiểm thử biên dưới',
  kind: 'practice',
  contribution: null,
  sourceRef: null,
  referenceUrl: null,
  observedAt: null,
  createdAt: '2026-01-01T00:00:00Z',
  text: 'Kiểm tra đầu vào 0.',
}
it('keeps prose as supplied when there is no code', () => {
  const { container } = render(<SourceCard source={source} citations={[]} />)
  expect(screen.getByText(source.text)).toBeVisible()
  expect(container.querySelector('code')).toBeNull()
})
it('highlights only matching Unicode ranges inside a code fence and keeps the explanation separate', () => {
  const prefix = '```py\n# 🧪\n'
  const excerpt = 'assert x'
  const text = `${prefix + excerpt}\n\`\`\`\nGiải thích riêng`
  const start = Array.from(prefix).length
  const citation = {
    evidenceRevisionId: 'rev',
    start,
    end: start + excerpt.length,
    excerpt,
    mappingDecisionId: null,
    mappingStatus: 'direct' as const,
  }
  const item = { ...source, text }
  const { container, rerender } = render(<SourceCard source={item} citations={[citation]} />)
  expect(screen.getByText('Giải thích riêng')).toBeVisible()
  const lines = container.querySelectorAll('code')
  expect(lines).toHaveLength(2)
  expect(lines[0]?.parentElement?.style.background).toBe('')
  expect(lines[1]?.parentElement?.style.background).toBeTruthy()
  rerender(<SourceCard source={item} citations={[{ ...citation, excerpt: 'mismatch' }]} />)
  expect(container.querySelectorAll('code')[1]?.parentElement?.style.background).toBe('')
})
