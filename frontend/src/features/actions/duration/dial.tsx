import { type PointerEvent, useId, useRef, useState } from 'react'
import knob from './knob.svg'

export const stops = [5, 10, 15, 20, 30, 45, 60] as const
export function validMinutes(value: number | null): value is number {
  return value !== null && Number.isSafeInteger(value) && value >= 1 && value <= 60
}
const last = stops.length - 1
const angleStep = 270 / last
const clamp = (n: number) => Math.max(0, Math.min(last, n))

// Measure clockwise from twelve o'clock. Keep the inactive arc at the bottom.
export function angleIndex(x: number, y: number) {
  const degrees = (Math.atan2(x, -y) * 180) / Math.PI
  return clamp(Math.round(degrees / angleStep + last / 2))
}

// The artwork has evenly spaced ticks, but the minute labels aren't linear.
export function needleAngle(minutes: number) {
  if (minutes < 5) return -90 - ((5 - minutes) * angleStep) / 8
  for (let i = 1; i < stops.length; i++) {
    const before = stops[i - 1],
      after = stops[i]
    if (before === undefined || after === undefined || minutes > after) continue
    return (i - 3 + (minutes - before) / (after - before)) * angleStep
  }
  return 180
}
function advance(value: number, direction: number) {
  if (direction > 0) return stops.find((n) => n > value) ?? 60
  return stops.findLast((n) => n < value) ?? 1
}

type Drag = { x: number; y: number; angle: number; position: number; dragging: boolean }
export function DurationDial({
  minutes,
  change,
}: {
  minutes: number | null
  change: (m: number | null) => void
}) {
  const help = useId()
  const handle = useRef<Drag | undefined>(undefined)
  const [turning, setTurning] = useState(false)
  const [lastValid, remember] = useState(validMinutes(minutes) ? minutes : 15)
  const value = validMinutes(minutes) ? minutes : lastValid
  function choose(n: number | null) {
    if (validMinutes(n)) remember(n)
    change(n)
  }
  function turn(event: PointerEvent<HTMLInputElement>) {
    const prev = handle.current
    if (!prev || !event.currentTarget.hasPointerCapture(event.pointerId)) return
    const rect = event.currentTarget.getBoundingClientRect()
    const x = event.clientX - rect.left - rect.width / 2
    const y = event.clientY - rect.top - rect.height / 2
    if (!prev.dragging && Math.hypot(event.clientX - prev.x, event.clientY - prev.y) < 5) return
    if (Math.hypot(x, y) < rect.width * 0.08) return
    const angle = (Math.atan2(x, -y) * 180) / Math.PI
    if (!prev.dragging) setTurning(true)
    // Integrate the shorter signed arc. Dragging across six o'clock stops at the end.
    const position = prev.dragging
      ? clamp(prev.position + (((angle - prev.angle + 540) % 360) - 180) / angleStep)
      : angleIndex(x, y)
    handle.current = { ...prev, angle, position, dragging: true }
    choose(stops[Math.round(position)] ?? value)
  }
  function nextStop() {
    choose(stops.find((n) => n > value) ?? 5)
  }
  return (
    <>
      <div className="flex min-h-[166px] items-center justify-center gap-3 rounded-[11px] border border-[#d4d4c8] bg-background px-2 py-4 shadow-[0_1px_white] sm:gap-8">
        <div className="relative aspect-square w-[clamp(110px,34vw,132px)] shrink-0 rounded-full">
          {/* The exported knob includes a fixed scale. Only its inner disc rotates. */}
          <img
            alt=""
            width={132}
            height={132}
            draggable={false}
            src={knob}
            className="pointer-events-none block select-none"
          />
          <img
            alt=""
            draggable={false}
            width={132}
            height={132}
            src={knob}
            className={
              turning
                ? 'absolute inset-0 pointer-events-none block select-none'
                : 'absolute inset-0 pointer-events-none block select-none motion-safe:transition-transform motion-safe:duration-300 motion-safe:ease-[cubic-bezier(.22,1.35,.38,1)]'
            }
            style={{
              clipPath: 'circle(37% at 50% 50%)',
              transform: `rotate(${needleAngle(value)}deg)`,
            }}
          />
          <input
            type="range"
            aria-label="Thời lượng"
            aria-valuetext={`${value} phút`}
            aria-describedby={help}
            min={1}
            max={60}
            value={value}
            className="peer absolute inset-0 m-0 size-full touch-none cursor-pointer rounded-full opacity-0 active:cursor-grabbing"
            onChange={(e) => choose(e.target.valueAsNumber)}
            onKeyDown={(event) => {
              const keys: Record<string, number> = {
                Home: 1,
                End: 60,
                ArrowUp: advance(value, 1),
                ArrowRight: advance(value, 1),
                ArrowLeft: advance(value, -1),
                ArrowDown: advance(value, -1),
                PageUp: Math.min(60, value + 5),
                PageDown: Math.max(1, value - 5),
                Enter: stops.find((n) => n > value) ?? 5,
                ' ': stops.find((n) => n > value) ?? 5,
              }
              const next = keys[event.key]
              if (typeof next !== 'number') return
              event.preventDefault()
              choose(next)
            }}
            onPointerDown={(e) => {
              if (e.button !== 0 || !e.isPrimary) return
              e.preventDefault()
              e.currentTarget.focus({ preventScroll: true })
              e.currentTarget.setPointerCapture(e.pointerId)
              handle.current = {
                x: e.clientX,
                y: e.clientY,
                angle: 0,
                position: 0,
                dragging: false,
              }
            }}
            onPointerMove={turn}
            onPointerUp={(e) => {
              if (!e.currentTarget.hasPointerCapture(e.pointerId)) return
              if (handle.current && !handle.current.dragging) nextStop()
              e.currentTarget.releasePointerCapture(e.pointerId)
            }}
            onLostPointerCapture={() => {
              handle.current = undefined
              setTurning(false)
            }}
          />
          <div
            aria-hidden
            className="pointer-events-none absolute inset-0 rounded-full peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-ring"
          />
        </div>
        <div className="grid min-w-0 gap-[7px] sm:w-[151px]">
          <span className="font-mono text-[11px] font-medium tracking-[1px] text-[#595951]">
            THỜI LƯỢNG
          </span>
          <div className="flex items-baseline gap-2">
            <input
              aria-label="Số phút"
              aria-invalid={!validMinutes(minutes)}
              aria-describedby={help}
              type="number"
              min={1}
              max={60}
              step={1}
              inputMode="numeric"
              value={minutes ?? ''}
              onChange={(e) =>
                choose(e.currentTarget.value === '' ? null : e.currentTarget.valueAsNumber)
              }
              onFocus={(e) => e.currentTarget.select()}
              className="min-h-11 w-[2.65ch] min-w-0 rounded-md border border-transparent border-b-input bg-transparent text-center font-mono text-[36px] font-medium leading-[41px] tracking-[-2px] tabular-nums [appearance:textfield] hover:border-input focus-visible:border-ring focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-ring aria-invalid:border-destructive sm:text-[41px] [&::-webkit-inner-spin-button]:appearance-none [&::-webkit-outer-spin-button]:appearance-none"
            />
            <span className="text-[16px] font-semibold tracking-[-0.3px] sm:text-[17px]">phút</span>
          </div>
          <p className="text-[13px] leading-5 tracking-[-0.2px] text-muted-foreground">
            Bấm để xoay một nấc
          </p>
        </div>
      </div>
      <p
        id={help}
        className={
          validMinutes(minutes)
            ? 'text-[13px] leading-5 text-muted-foreground'
            : 'text-[13px] leading-5 text-destructive'
        }
        aria-live="polite"
      >
        {validMinutes(minutes)
          ? 'Kéo để xoay hoặc nhập trực tiếp từ 1 đến 60 phút.'
          : 'Nhập số phút nguyên từ 1 đến 60.'}
      </p>
    </>
  )
}
