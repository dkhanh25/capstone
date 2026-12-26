---
type: "Design"
title: "UC00 account access"
description: "Mobile and desktop access states for direct navigation and reminder links."
tags: ["frontend", "UC00"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-26T08:10:00Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"D36","resource":"/docs/decisions/d36.md","title":"Account access"},{"id":"UC00","resource":"/contracts/uc00-accounts/openapi.yaml","title":"Account API"}]
---

# UC00 account access

This proposal fills the direct-entry gap in [UC00](../../report/research/rp07-use-cases.md). Frame names and IDs were checked on the Eterate canvas. Field content and prototype connections remain unverified. Apply [D36](../decisions/d36.md), [D39](../decisions/d39.md) and the [browser contract](../../contracts/uc00-accounts/README.md) when interpreting older frames.

| Entry | Mobile | Desktop | Scope |
| --- | --- | --- | --- |
| UC00-M01–03, A01 | [M12.01](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-424) | [D12.01](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-312) | Sign in, register, verify email |
| UC00-A02 | [M13](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=37-104122) | [D13](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=37-77933) | Recovery from 12.03, new password on 13.05 |
| UC08a-A02 via UC00 | [M27](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=38-153697) | [D27](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=38-131476) | Open a reminder and check access before resuming |

## Direct entry and expiry

Keep public forms outside the protected workspace. The proposed login path is `/login`. Keep the two email paths exactly as specified by the API.

```mermaid
flowchart TD
  A["Open a protected page"] --> B{Token present?}
  B -->|No| L["12.01 · Đăng nhập"]
  B -->|Yes| C["GET /sessions/current"]
  C -->|401| X["Clear expired session and private cache"]
  X --> L
  C -->|Offline or 5xx| R["Không thể kiểm tra phiên · Thử lại"]
  R --> C
  L --> S["POST /sessions"]
  S -->|Invalid credentials| L
  S -->|Success| P{"Can this account open the destination?"}
  C -->|Valid| P
  P -->|Yes| W["Requested page"]
  P -->|No| D["Không thể mở liên kết · Về mục tiêu"]
```

Remember only a recognized internal workspace destination in the current tab. Reject external targets, public auth routes and email secrets. Default to `/goals` when there is no safe destination. Replace the login history entry on success. Reload data for the signed-in owner. For a reminder use 27.01–03 for sign-in and failure, then 27.04–05 for access checks. A denied or missing resource must never start another login loop.

## Form layout and responses

Use the same reading order on desktop and mobile. Center a single column on desktop. On mobile use the available width, allow vertical scrolling with the keyboard open and keep actions in document flow. Hide workspace navigation and private content until access is established.

1. Show **Đăng nhập**. Only after a previously authenticated session expires, add “Phiên của bạn đã hết hạn. Vui lòng đăng nhập lại.” For a reminder use **Đăng nhập để tiếp tục** without identifying the target.
2. Show **Email** and **Mật khẩu** with persistent labels, email keyboard, username and current-password autofill, and a labelled **Hiện mật khẩu** toggle.
3. Offer **Quên mật khẩu?**, primary **Đăng nhập**, then **Chưa có tài khoản? Đăng ký**. Keep **Gửi lại email xác minh** accessible without revealing registration status.
4. While submitting, show **Đang đăng nhập…** and prevent duplicate requests. On `401 invalid_credentials` stay on the form, preserve email and announce “Email hoặc mật khẩu chưa đúng.” On session creation failure show “Chưa thể đăng nhập. Vui lòng thử lại.” Allow explicit resubmission.

## Email paths

| Screen | Fields and action | Result |
| --- | --- | --- |
| 12.02 · Đăng ký | Tên hiển thị, Email, Mật khẩu, Nhập lại mật khẩu. Compare locally. Send only displayName, email and password to POST /accounts. | 202 → Kiểm tra hộp thư. Offer Gửi lại email xác minh via POST /email-verifications. |
| Xác minh email | Open `/verify-email#id=…&token=…`. Ask for the registration password. Submit token and password to POST /email-verifications/{id}/confirm. | 204 → Email đã được xác minh → Đăng nhập. Resending replaces the prior verification link. |
| 12.03 · Quên mật khẩu | Email → Gửi liên kết via POST /recoveries. | 202 → Kiểm tra hộp thư. A new request leaves earlier unexpired links usable until a reset succeeds. |
| 13.05 · Đặt lại mật khẩu | Open `/reset-password#id=…&token=…`. Compare Mật khẩu mới and Nhập lại mật khẩu mới locally. Send token and newPassword to POST /recoveries/{id}/confirm. | Success → Đã đặt lại mật khẩu → Đăng nhập. All previous sessions are revoked. |

New passwords allow spaces and require at least 15 characters. Never trim them or apply this minimum to sign-in. Read fragments into memory, remove them from the displayed URL and keep secrets out of logs and return paths. Never confirm on page load. Use neutral receipts for any valid address. For missing, expired (15 minutes) or consumed links offer the corresponding new email request. Honor Retry-After on 429.

## Acceptance checks

- At 320, 390 and 1280 CSS pixels, open /goals, /plan and /criteria in a fresh profile. Reach login immediately without an expiry warning. Complete the form by keyboard with visible focus and no horizontal scrolling.
- Verify valid reload, expired session, wrong password, offline retry and denied reminder separately. Check that successful login returns to the original permitted page and that switching owners exposes no previous data.
- Open both email links in a fresh tab. Exercise success, invalid link, resend, rate limiting and password mismatch. Neither link alone opens the workspace.
- UC00-M04 · Đăng xuất calls DELETE /sessions/current. On success or 401 clear the token and private state across tabs. If the response is lost, offer retry without claiming server revocation. Back must not reveal private content.
