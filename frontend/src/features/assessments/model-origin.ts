/** The stored origin names the provider's model. Learners only need to know whether an AI judged it. */
export function assessmentSource(origin: string) {
  const simulated = origin
    .split(',')
    .every((name) => ['fake-adapter', 'fixture-adapter'].includes(name.trim()))
  return simulated ? 'Giả lập' : 'AI trong Eterate'
}
