const paths = [
  '/today',
  '/goals',
  '/criteria',
  '/plan',
  '/history',
  '/evidence',
  '/schedule',
  '/privacy',
  '/catalog',
]
const filters = ['goalId', 'state', 'tab', 'personalId', 'cursor', 'sourceKind', 'inUse']
export function destination(next?: string) {
  const [path = '', query] = (next ?? '').replace(/#.*/, '').split('?')
  if (!paths.includes(path)) return '/goals'
  const params = new URLSearchParams(query)
  for (const key of [...params.keys()]) if (!filters.includes(key)) params.delete(key)
  return path + (params.size ? `?${params}` : '')
}
export function loginUrl(expired = false) {
  const params = new URLSearchParams({ next: destination(location.pathname + location.search) })
  if (expired) params.set('expired', 'yes')
  return `/login?${params}`
}
