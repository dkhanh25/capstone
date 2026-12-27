import axios, { type AxiosError, type AxiosRequestConfig, type AxiosResponse } from 'axios'
export type ErrorType<T> = AxiosError<T>
export const sessionKey = import.meta.env.MODE === 'mock' ? 'eterate.demo' : 'eterate.access'
const client = axios.create({ timeout: 15000 })
const metadata = new WeakMap<object, AxiosResponse['headers']>()
export function responseHeaders(data: object) {
  return metadata.get(data)
}
export function clearSession(expired = false) {
  localStorage.removeItem(sessionKey)
  window.dispatchEvent(new CustomEvent('eterate:logout', { detail: { expired } }))
}
client.interceptors.request.use((config) => {
  const url = new URL(client.getUri(config), window.location.origin)
  if (url.origin !== window.location.origin || !url.pathname.startsWith('/api/v1/'))
    throw Error('Unexpected API destination')
  if (
    config.method === 'get' &&
    /^\/api\/v1\/deletion-requests\/[\w-]+$/.test(url.pathname) &&
    config.headers.has('Authorization')
  )
    return config
  const isPublic =
    config.method === 'post' &&
    /^\/api\/v1\/(accounts|sessions|(?:recoveries|email-verifications)(?:\/[\w-]+\/confirm)?)$/.test(
      url.pathname,
    )
  const token = isPublic ? null : localStorage.getItem(sessionKey)
  if (token) config.headers.set('Authorization', `Bearer ${token}`)
  return config
})
client.interceptors.response.use(
  (response) => {
    if (response.data && typeof response.data === 'object')
      metadata.set(response.data, response.headers)
    return response
  },
  (error) => {
    if (
      axios.isAxiosError(error) &&
      error.response?.status === 401 &&
      error.config?.headers.Authorization === `Bearer ${localStorage.getItem(sessionKey)}`
    )
      clearSession(
        error.config.method !== 'delete' || !error.config.url?.endsWith('/sessions/current'),
      )
    return Promise.reject(error)
  },
)
export async function request<T>(
  config: AxiosRequestConfig,
  options?: AxiosRequestConfig,
): Promise<T> {
  const response = await client.request<T>({
    ...config,
    ...options,
    headers: { ...config.headers, ...options?.headers },
  })
  return response.data
}
