import { addDays, startOfDay } from 'date-fns'
import { useEffect, useState } from 'react'

export function useLocalDay() {
  const [day, setDay] = useState(() => startOfDay(new Date()))
  useEffect(() => {
    const timer = window.setTimeout(
      () => setDay(startOfDay(new Date())),
      addDays(day, 1).getTime() - Date.now(),
    )
    return () => window.clearTimeout(timer)
  }, [day])
  return [day, setDay] as const
}
