# UC00 account access

[OpenAPI](openapi.yaml) · [Synthetic cases](fixture.json) · [D36](../../docs/decisions/d36.md) · [FR01 AC01–02 and AC04–05](../../docs/requirements/functional/fr01.md)

Approved by Khánh in D36 and by Nam in [D39](../../docs/decisions/d39.md). The backend implements all nine operations.

## Browser flow

1. Send display name, email and password to `POST /accounts`. Compare confirmation locally. Repeated registration cannot overwrite an account. Send or resend through `POST /email-verifications`. Both flows use generic 202 receipts. The email supplies the challenge ID and secret in a link to `/verify-email#id=<id>&token=<secret>`. The part after `#` never reaches a server log. Submit them via `POST /email-verifications/{id}/confirm`. Keep the secret in the JSON body. A successful 204 enables login.
2. `POST /sessions` returns `accessToken`, `tokenType` and `session`. Store only the token in localStorage. Attach it to same-origin API requests using the HTTP bearer scheme. Never forward it to email links, model providers or download destinations. Never put credentials in URLs or logs. Render untrusted evidence as text. See D36 for the accepted script-exposure risk.
3. On reload call `GET /sessions/current`. Enforce both expiries on every protected request. A valid request moves the idle cutoff to the earlier of now plus 30 minutes and the fixed absolute expiry. Avoid background keepalive polling. Roles never bypass owner checks. Revoke immediately on account deletion.
4. `DELETE /sessions/current` revokes only the current token. Clear it from storage and synchronize tabs on logout or expired access. If a response is lost, retry while the token is available. A 401 means it no longer grants access. Offline local removal alone cannot guarantee server revocation.
5. `POST /recoveries` returns 202 for every valid email with comparable timing and no account identifiers. The email links to `/reset-password#id=<id>&token=<secret>`. A new request keeps earlier links valid until one is used or 15 minutes pass. `POST /recoveries/{id}/confirm` consumes the email token before its 15-minute deadline. Only one concurrent confirmation can succeed. Replace the password and revoke every active token atomically. Sign in again.
6. `PATCH /accounts/current` changes the display name for D11.02 and D13.07 and returns the updated session. The last write wins.

## Errors and retries

Use `401 invalid_credentials` for failed login and `401 authentication_required` for invalid access. Do not disclose whether an email is registered. Use `403 forbidden` for a missing operator role and 404 for inaccessible owner resources. Correct malformed requests on 400, content type on 415 and inputs on 422. Request a fresh link for an invalid or consumed challenge. Respect 429 Retry-After. On 500 or 503 retry reads with backoff. After ambiguous writes check login or request a new link. Never replay a stored plaintext token.

## Protocol rules

- The verification confirmation asks for the registration password again to bind verification to the intended registration. Resending replaces the pending challenge. Verification and recovery links both last 15 minutes. One email address can request three resends in any 15 minutes. A recovery email counts the first request and three resends, so the fifth request in the window gets `429`. Count the submitted address even when no account exists, so `429` reveals nothing.
- Public requests use generic receipts, throttling and atomic single-use challenges instead of owner-scoped idempotency keys. A login is a new device grant. Store only token hashes. No refresh token or cookie fallback.
- DEC-9 selects a Google mail account for the demo. Fixtures model independent cases, including duplicate registration, concurrent confirmation, expired tokens and storage failure.
