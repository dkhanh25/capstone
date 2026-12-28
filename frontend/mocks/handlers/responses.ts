const codes: Record<number, string> = {
  400: 'invalid_request',
  401: 'authentication_required',
  403: 'forbidden',
  404: 'resource_not_found',
  409: 'idempotency_conflict',
  412: 'stale_revision',
  422: 'invalid_goal',
  429: 'rate_limited',
  500: 'internal_error',
  503: 'service_unavailable',
}
export function json(data: unknown, status = 200, headers: Record<string, string> = {}) {
  return Response.json(data, {
    status,
    headers: { 'Cache-Control': 'no-store', 'X-Correlation-ID': crypto.randomUUID(), ...headers },
  })
}
export function problem(status: number, code = codes[status] ?? 'mock_unhandled', field?: string) {
  const correlationId = crypto.randomUUID()
  return json(
    {
      status,
      code,
      correlationId,
      type: `/problems/${code.replaceAll('_', '-')}`,
      title: code,
      ...(field
        ? {
            errors: [
              {
                pointer: field.startsWith('#/') ? field : `/${field}`,
                detail: 'Vui lòng kiểm tra giá trị này.',
              },
            ],
          }
        : {}),
    },
    status,
    {
      'Content-Type': 'application/problem+json',
      'X-Correlation-ID': correlationId,
      ...(status === 401 ? { 'WWW-Authenticate': 'Bearer realm="eterate"' } : {}),
      ...(status === 429 || status === 503 ? { 'Retry-After': '2' } : {}),
    },
  )
}
