import { useRef } from 'react'
export function useIntent() {
  const ref = useRef<{ hash: string; key: string } | null>(null)
  return {
    key: (payload: unknown) => {
      const hash = JSON.stringify(payload)
      if (ref.current?.hash !== hash) ref.current = { hash, key: crypto.randomUUID() }
      return ref.current.key
    },
    clear: () => {
      ref.current = null
    },
  }
}
