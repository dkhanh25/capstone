import { FileCode2 } from 'lucide-react'
import type { Citation } from '@/api/generated/uc03-assessments'
import { kinds } from '@/features/evidence'
import type { Source } from './use-sources'

export function SourceCard({ source, citations }: { source: Source; citations: Citation[] }) {
  const { text, sourceRef, contribution, title, revisionNo } = source
  const filename = sourceRef?.match(/[^/\\\s]+\.(?:py|tsx?|jsx?|java|cs|cpp|c|go|rs|sql)$/i)?.[0]
  const fenced = /^```([^\n]*)\n([\s\S]*?)\n```(?:\r?\n|$)/.exec(text)
  const code =
    fenced?.[2] ??
    (filename || /^(?:def \w+\(|function \w+\(|public (?:class|static) )/m.test(text) ? text : null)
  const prose = fenced ? text.slice(fenced[0].length).trim() : code === null ? text : ''
  const chars = Array.from(text)
  const ranges = citations.filter((q) => chars.slice(q.start, q.end).join('') === q.excerpt)
  let offset = fenced ? Array.from(fenced[0].split('\n')[0] ?? '').length + 1 : 0
  const lines = code?.split('\n').map((line) => {
    const start = offset
    offset += Array.from(line).length + 1
    return { start, line, active: ranges.some((q) => q.start < offset - 1 && q.end > start) }
  })
  return (
    <section className="panel grid gap-5" id={`source-${source.revisionId}`} tabIndex={-1}>
      <div className="flex items-center justify-between gap-3">
        <h2>{title}</h2>
        <span className="rounded border bg-muted px-1.5 text-xs font-medium">v{revisionNo}</span>
      </div>
      <div className="flex flex-wrap items-center gap-2 text-[13px] text-muted-foreground">
        <span className="rounded bg-muted px-2 py-1 text-xs font-medium text-foreground">
          ● Phiên bản đã chọn
        </span>
        {lines ? 'Đoạn mã' : kinds[source.kind]}
        {sourceRef && !filename && ` · ${sourceRef}`}
      </div>
      {lines && (
        <div className="overflow-hidden rounded-xl bg-[#21221f] font-mono text-xs text-[#f5f2ea]">
          <div className="flex items-center gap-2 border-b border-white/20 p-3.5">
            <FileCode2 size={16} />
            {filename || fenced?.[1] || title}
          </div>
          <div className="py-3">
            {lines.map(({ start, line, active }, i) => (
              <div
                key={start}
                className="flex border-l-[3px] pr-3 leading-[26px] whitespace-pre-wrap"
                style={{
                  borderColor: active ? '#ff5725' : 'transparent',
                  background: active ? '#48473f' : undefined,
                }}
              >
                <span aria-hidden className="min-w-9 shrink-0 pl-3 text-[#bcbcb2] select-none">
                  {i + 1}
                </span>
                <code className="min-w-0">{highlight(line)}</code>
              </div>
            ))}
          </div>
        </div>
      )}
      {prose && (
        <div>
          {lines && <h3 className="mb-2 font-semibold">Lời giải thích đi kèm</h3>}
          <blockquote className="border-l-[3px] border-ring bg-muted px-4 py-3 leading-relaxed whitespace-pre-wrap">
            {prose}
          </blockquote>
        </div>
      )}
      {contribution && (
        <div>
          <h3 className="mb-2 font-semibold">Phần đóng góp của bạn</h3>
          <p className="whitespace-pre-wrap">{contribution}</p>
        </div>
      )}
      {lines && (
        <p className="text-[13px] text-muted-foreground">
          Trang này chỉ hiển thị mã, không chạy mã.
        </p>
      )}
    </section>
  )
}

function highlight(line: string) {
  const parts = []
  let end = 0
  for (const match of line.matchAll(/\b(def|assert|not|if|or|return|else|function|const|let)\b/g)) {
    parts.push(
      line.slice(end, match.index),
      <span key={match.index} className="text-[#ff794f]">
        {match[0]}
      </span>,
    )
    end = match.index + match[0].length
  }
  return [...parts, line.slice(end)]
}
