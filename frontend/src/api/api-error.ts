import type { AxiosError } from 'axios'
export type Problem = {
  code: string
  status: number
  correlationId?: string
  errors?: { pointer: string; detail: string }[]
}
export type ApiError = AxiosError<Problem>
export function fieldErrors(problem: Problem) {
  return Object.fromEntries(
    (problem.errors ?? []).map(({ pointer, detail }) => [pointer.split('/').at(-1), detail]),
  )
}
