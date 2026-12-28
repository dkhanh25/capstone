/** Stored results retain the adapter used when the run completed. */
export function assessmentSource(origin: string) {
  return origin
    .split(',')
    .map((name) => {
      const id = name.trim()
      return id === 'fake-adapter' || id === 'fixture-adapter' ? 'Giả lập' : id
    })
    .join(', ')
}
