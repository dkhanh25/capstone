import { z } from 'zod'
import { scenarios } from '../../../contracts/uc00-accounts/fixture.json'
import type { DB } from '../db/create-db'
import { json, problem } from './responses'

const email = z.strictObject({ email: z.email() })
const password = z.string().refine((v) => Array.from(v).length >= 15)
const register = email.extend({ displayName: z.string().trim().min(1), password })
const login = email.extend({ password: z.string().min(1) })
const token = z.string().min(1)
const verify = z.strictObject({ token, password: z.string().min(1) })
const reset = z.strictObject({ token, newPassword: password })
// Only synthetic fixture credentials are accepted. Never persist submitted secrets in the dashboard.
export async function access(db: DB, operation: string, id: string | undefined, req: Request) {
  const { login: grant, verify: verification, reset: recovery } = scenarios
  switch (operation) {
    case 'registerAccount':
    case 'requestEmailVerification':
    case 'requestRecovery': {
      const schema = operation === 'registerAccount' ? register : email
      if (!schema.safeParse(await req.json()).success) return problem(422, 'invalid_input')
      return json(scenarios.register.response.body, 202)
    }
    case 'createSession': {
      const input = login.safeParse(await req.json())
      if (!input.success) return problem(422, 'invalid_input')
      const expected = db.access.reset
        ? recovery.request.body.newPassword
        : grant.request.body.password
      if (input.data.email !== grant.request.body.email || input.data.password !== expected)
        return problem(401, 'invalid_credentials')
      db.settings.session = 'owner'
      return json(grant.response.body)
    }
    case 'confirmEmailVerification': {
      const input = verify.safeParse(await req.json())
      if (!input.success) return problem(422, 'invalid_input')
      if (
        db.access.verified ||
        id !== 'ev1' ||
        input.data.token !== verification.request.body.token ||
        input.data.password !== verification.request.body.password
      )
        return problem(422, 'invalid_verification_challenge')
      db.access.verified = true
      return new Response(null, { status: 204 })
    }
    case 'confirmRecovery': {
      const input = reset.safeParse(await req.json())
      if (!input.success) return problem(422, 'invalid_input')
      if (db.access.reset || id !== 'rec1' || input.data.token !== recovery.request.body.token)
        return problem(422, 'invalid_recovery_challenge')
      db.access.reset = true
      db.settings.session = 'expired'
      return new Response(null, { status: 204 })
    }
  }
}
