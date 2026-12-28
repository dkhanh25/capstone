import printUrl from './iteration.svg'

// The phase-two curve from the RP12 Eterate prototype, precomputed for first paint.
export function Iteration() {
  return (
    <div className="iteration-print" aria-hidden="true">
      <img src={printUrl} width={398} height={236} alt="" fetchPriority="high" />
    </div>
  )
}
