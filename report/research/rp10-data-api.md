---
type: "Analysis"
title: "RP10 — Thiết kế dữ liệu và hợp đồng API"
description: "Schema logic, ranh giới giao dịch và hợp đồng HTTP để pair review."
tags: ["RP10", "data", "api"]
status: "draft"
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id":"ARCH","resource":"/docs/decisions/d32.md","title":"Approved architecture"},{"id":"DOMAIN","resource":"/docs/domain/rp08-model-contracts.md","title":"Lifecycle and conceptual-domain contracts"},{"id":"HTTP","resource":"https://www.rfc-editor.org/rfc/rfc9110.html","title":"HTTP Semantics"},{"id":"PROBLEM","resource":"https://www.rfc-editor.org/rfc/rfc9457.html","title":"Problem Details for HTTP APIs"},{"id":"TX","resource":"https://www.postgresql.org/docs/current/transaction-iso.html","title":"Transaction isolation example"}]
---

# RP10 — Thiết kế dữ liệu và hợp đồng API

Baseline thiết kế dữ liệu và API đã được duyệt theo [D33](../../docs/decisions/d33.md), dựa trên [kiến trúc RP09](../../docs/decisions/d32.md). Dữ liệu thể hiện quyền sở hữu, phiên bản đã dùng và phạm vi được phép hiển thị kết quả. Tên bảng, route và payload minh họa hợp đồng logic của mục 3.2 và 3.4.

## 1. Mô hình quan hệ và từ điển dữ liệu

Ba hình dùng số lượng ở hai đầu quan hệ. Các entity xuất hiện lặp lại là cùng một entity logic.

![ERD 01 — Mục tiêu, minh chứng và tiêu chí](../images/rp10/erd-01.png)

![ERD 02 — Inference và căn cứ đánh giá](../images/rp10/erd-02.png)

![ERD 03 — Kế hoạch, rà soát và vòng đời](../images/rp10/erd-03.png)

Hình tập trung vào quan hệ chính. Bảng dưới bổ sung khóa, dữ liệu và ràng buộc. Mỗi bản ghi có ID mờ do server cấp. Mốc thời gian lưu dưới dạng instant UTC. Lịch người dùng giữ thêm timezone IANA và giờ địa phương. Trạng thái hữu hạn có miền giá trị theo [ST01–ST09](../../docs/domain/rp08-model-contracts.md#stateeventguardeffect-register).

| Nhóm | Bảng và trường chính | Ràng buộc nghiệp vụ |
| --- | --- | --- |
| Tài khoản | `Account(id, state)`, `AccountRole(accountId, role)`, `AuthSession`/`RecoveryChallenge` theo phương án xác thực | Phiên và quyền có thể thu hồi. Operator quản lý catalog qua quyền riêng. Không dùng thông tin xác thực làm dữ liệu export. |
| Mục tiêu | `Goal(id, ownerId, state, currentRevisionId)`, `GoalRevision(id, goalId, revisionNo, skillContext, availability, createdAt)`, `GoalCriterion(goalRevisionId, criterionVersionId)` | `(goalId, revisionNo)` duy nhất. Phân biệt thay đổi scope kỹ năng với thay đổi thời gian dành cho kế hoạch. |
| Catalog | `Criterion(id, scope, ownerId?)`, `CriterionVersion(id, criterionId, versionNo, status, conditions, rationale)`, `CriterionSource`, `CatalogReview` | `shared` và `personal` có điều kiện owner riêng. Mỗi lần review gắn với chính nội dung draft đã đọc. Publish yêu cầu source và review hợp lệ. Nội dung published bất biến. Retire chặn chọn mới và giữ lịch sử được phép. |
| Minh chứng | `Evidence(id, ownerId, sourceKind, currentRevisionId)`, `EvidenceRevision(id, evidenceId, revisionNo, text, sourceRef, contribution, observedAt)`, `EvidenceSpan(id, evidenceRevisionId, locator)` | Reflection và ý kiến thuật lại giữ nhãn provenance riêng. Locator thuộc đúng revision. Thay đổi tạo revision mới. Quan hệ goal–evidence qua bảng nối có cùng owner. |
| Inference | `InferenceRun(id, ownerId, goalRevisionId, taskKind, state, reason, submittedAt, deadlineAt, methodVersion, retryOf?)`, `RunEvidence`, `RunCriterion`, `RunContextRef`, `InferenceAttempt` | Input ghim theo version và loại tác vụ. `RunContextRef` triển khai qua các bảng nối có FK theo loại, gồm action/review khi được sử dụng. Attempt giữ mã và metadata vận hành, hạn chế giữ body riêng tư. |
| Đối sánh và nhận định | `MappingProposal(id, runId, criterionVersionId)`, `MappingProposalSource`, `MappingDecision(id, proposalId, decisionNo, choice, reason)`, `MappingDecisionSource`, `Assessment(id, goalId, criterionVersionId, runId?, support, currentness, methodVersion, createdAt)`, `AssessmentSource` | Proposal và decision là bản ghi riêng. Rejected loại khỏi căn cứ. Assessment truy về cả evidence revision/span và mapping decision đã dùng. Support độc lập với currentness. Current tối đa một snapshot cho cùng slot goal–criterion logic. |
| Kế hoạch và review | `PrioritySelection`, `PlanRevision(id, goalId, versionNo, authoredBy, sourceAssessmentId?)`, `PlanAction`, `Action(id, goalId, state, currentRevisionId)`, `ActionRevision`, `ActionResult`, `Review`, `PlanReviewBasis`, `UsefulnessFeedback` | Một plan revision tham chiếu đúng action revisions. Hoàn thành cần result note/ref, kể cả việc làm ngoài hệ thống. Review ghi context và lựa chọn tiếp tục. Feedback gắn với phiên bản gợi ý cụ thể. |
| Nhắc và vòng đời | `Reminder(id, goalId, scheduleVersion, dueAt, timezone, state, emailOptIn)`, `Delivery(id, reminderId, scheduleVersion, dueAt, channel, state)`, `DeliveryAttempt`, `Export`, `ExportSource`, `DeleteRequest`, `DeletionMarker` | Một logical delivery duy nhất theo lịch, thời điểm và kênh. Unknown cần đối soát. Export giữ phạm vi snapshot và hạn tải. Dấu xóa giữ ID và phạm vi tối thiểu để chặn restore nhầm. |
| Vận hành | `Job(id, kind, state, availableAt, deadlineAt, leaseUntil, claimGeneration)`, các liên kết job–run/export/delete/delivery có FK, `RequestReceipt`, `BudgetPeriod`, `BudgetReservation` | Job và trạng thái nghiệp vụ là hai đối tượng. Receipt duy nhất theo chủ thể, loại thao tác và khóa gửi lại. Reservation theo run và kỳ ngân sách. |

Với bản ghi riêng tư, FK ghép `(ownerId, resourceId)` tại các quan hệ chéo như goal–evidence và run–input loại bỏ liên kết khác owner ngay cả khi ID hợp lệ. Kiểm tra policy tại API và điểm chuẩn bị/ghi output. Criterion dùng chung chỉ đi qua nhánh quyền riêng của catalog. Mô hình lưu FK cho danh tính, quyền, trạng thái và quan hệ cần truy vấn. JSON có schema phiên bản phù hợp với payload biến đổi theo loại tác vụ. Theo dõi phụ thuộc nguồn qua bảng nối truy vấn được, gồm provenance trực tiếp và các nguồn gián tiếp từ assessment/plan/review, để tìm mọi output và export chịu ảnh hưởng khi xóa. [W3C PROV-O](https://www.w3.org/TR/prov-o/).

## 2. Khóa, chỉ mục và ranh giới giao dịch

| Truy vấn | Chỉ mục hoặc ràng buộc đề xuất | Lý do |
| --- | --- | --- |
| Danh sách goal và evidence của owner | `(ownerId, state, updatedAt, id)` cho danh sách theo trạng thái; `(ownerId, updatedAt, id)` cho danh sách chung nếu kế hoạch truy vấn cần | Phân trang cursor với ID làm thứ tự phụ. So workload W1 trước khi duy trì cả hai index. |
| Lịch sử và current | Unique `(entityId, revisionNo)` trên bảng revision. Slot current có khóa `(goalId, criterionId)` và FK snapshot. | Tra phiên bản nhanh. Khóa slot khi thay current. Kiểm tra phiên bản criterion và phạm vi tương đương khi so lịch sử. |
| Redact theo nguồn | Index theo `sourceRevisionId` và `affectedArtifactId` trên bảng nối. Index `ExportSource` theo nguồn. | Tìm ngược output hoặc export phụ thuộc. Soát cả đường suy ra qua nhiều nguồn. |
| Nhận việc và lịch đến hạn | `Job(kind, state, availableAt, id)`, `Job(state, leaseUntil)`, `Reminder(state, dueAt)` | Phân luồng inference, export, purge và nhắc. Tìm task chờ hoặc claim hết hạn mà không quét toàn bộ. |
| Chống tạo trùng | Unique receipt theo `(actorId, operationKind, key)`, unique delivery theo `(reminderId, scheduleVersion, dueAt, channel)`, unique reservation theo run | Duy trì khi submit lại, task chạy trùng hoặc tiến trình restart. |

| Giao dịch | Việc ghi cùng nhau và xử lý cạnh tranh |
| --- | --- |
| Sửa evidence/goal hoặc owner review | So revision dự kiến, append bản mới, cập nhật con trỏ và đánh dấu phạm vi bị ảnh hưởng. Nếu đọc current theo phụ thuộc, read path phải kiểm tra revision mới ngay từ lúc commit. Giữ proposal và quyết định cũ theo quyền. |
| Nhận inference | Kiểm tra quyền, version, duplicate key và quota/budget. Commit receipt, run, các tham chiếu input, reservation và job trong một giao dịch. Khi hai request tranh cùng budget, khóa hoặc cập nhật có điều kiện cùng bản ghi kỳ ngân sách. |
| Claim và hoàn tất | Claim ngắn bằng cập nhật có điều kiện. Tăng `claimGeneration`, gán lease rồi commit trước khi gọi mạng. Hoàn tất kiểm tra generation, quyền, dấu xóa, deadline, phiên bản và trạng thái run. Commit kết quả, trạng thái, con trỏ current nếu đủ điều kiện và accounting. Job hết lease có thể được nhận lại trong deadline. |
| Hủy và kết quả đến muộn | Hủy và hoàn tất cùng tranh cập nhật trạng thái run. Nếu hủy đã commit, lượt cũ mất quyền ghi dữ liệu. Timeout biểu diễn `failed` với reason `timed_out`. Output hợp lệ nhưng nguồn đã đổi chỉ có thể là historical nếu còn quyền và không bị chặn. |
| Xóa và phục hồi | Commit dấu xóa và chặn đọc/tái sử dụng/download trước ack. Job dọn active trong 24 giờ, bao gồm dữ liệu suy ra và file export. Backup giữ tối đa bảy ngày. Replay dấu xóa trước khi mở restore. Giữ marker qua mọi backup nó chi phối. |
| Dispatch và export | Giữ snapshot tham chiếu được phép. Kiểm tra lại quyền trước khi publish/download export. Email kiểm tra consent, lịch và target trước handoff. Nếu kết quả bàn giao không rõ, cần đối soát trước khi gửi lại. |

Cùng một khóa submit và cùng payload trả về resource đã tạo. Payload khác với cùng khóa nhận `409`. Commit có thể kiểm soát trùng kết quả nội bộ. Lời gọi ngoài có thể đã được gửi khi host dừng, nên retry phải theo hạn, khả năng đối soát/khử trùng của provider và chi phí đã dành trước. RP13 chọn cơ chế cụ thể phù hợp DB. Row locking và mức cô lập là hai công cụ để thực hiện hợp đồng này. [Ví dụ mức cô lập giao dịch](https://www.postgresql.org/docs/current/transaction-iso.html) · [Ví dụ nhận việc qua bảng](https://www.postgresql.org/docs/current/sql-select.html#SQL-FOR-UPDATE-SHARE).

## 3. API theo use case

Đề xuất HTTP JSON dưới `/api/v1`. `O` là owner của tài nguyên, `C` là operator có quyền catalog, `A` là thao tác tài khoản công khai có kiểm tra riêng. Các route gộp trong bảng chia sẻ hợp đồng quyền. Tài nguyên riêng luôn lấy owner từ phiên. Các API danh sách trả `{items, nextCursor}`. Các cập nhật có khả năng ghi đè gửi `If-Match` theo ETag của resource đã đọc. Lỗi trả `application/problem+json` với mã logic ổn định. [RFC 9110 §§13.1.1, 15.3.3, 15.5.13](https://www.rfc-editor.org/rfc/rfc9110.html) · [RFC 9457 §3](https://www.rfc-editor.org/rfc/rfc9457.html).

| UC | API và quyền | Đầu vào → phản hồi hoặc hiệu ứng |
| --- | --- | --- |
| UC00 | `POST /accounts`, `/sessions`, `/recoveries`, `/recoveries/{id}/confirm` (A), `DELETE /sessions/current` (O) | Dữ liệu truy cập/phục hồi theo phương án xác thực → account/session hoặc phản hồi phục hồi chung. Token hết hạn hay dùng lại bị từ chối. |
| UC01 | `POST /goals`, `GET /goals/{id}`, `PATCH /goals/{id}`, `POST /goals/{id}/transitions`, `GET /catalog/criteria` (O) | Mục tiêu, scope, context, phiên bản tiêu chí → goal revision/ETag, trạng thái hoặc danh sách được phép. Tiêu chí retire trả lỗi khi chọn mới. |
| UC02 | `GET/POST /goals/{id}/evidence`, `GET /evidence/{id}/revisions`, `PATCH /evidence/{id}` (O) | Nguồn, nội dung, đóng góp, locator → evidence/revision và hiệu lực liên quan. Xóa qua yêu cầu UC09. |
| UC03 | `POST /goals/{id}/inference-runs`, `GET /inference-runs/{id}`, `POST /inference-runs/{id}/cancel`, `POST /mapping-proposals/{id}/decisions`, `GET /goals/{id}/assessments` (O) | Task và input revisions → run pending/terminal, proposal hoặc assessment. Decision confirm/correct/reject tạo revision riêng. Retry chủ động sau terminal tạo run mới. |
| UC04 | `GET /assessments/{id}/gaps`, `POST /goals/{id}/priorities` (O) | Nhận định trả `gapId` cho từng điều kiện. Owner gửi `gapId`, `expectedPriorityId` và lý do để xác nhận ưu tiên. Kế hoạch nhận `priorityId` khi owner lưu bước. |
| UC05 | `POST /goals/{id}/plan-revisions`, `POST /goals/{id}/actions`, `PATCH /actions/{id}`, `POST /actions/{id}/transitions`, `POST /actions/{id}/results`, `POST /suggestions/{id}/feedback` (O) | Version dự kiến, bước tiếp theo, kết quả hoặc feedback → bản ghi mới. Complete cần result note/ref. Gợi ý không tự ghi đè kế hoạch. |
| UC06 | `POST /goals/{id}/reviews`, `GET /goals/{id}/history`, `GET /goals/{id}/resume` (O) | Kết quả, trở ngại và context → review/đề xuất bước tiếp. Lịch sử nêu phiên bản và khác biệt về phạm vi trước khi so. Resume trả công việc đang làm và bản nháp còn được phép. |
| UC07 | `POST /catalog/criteria`, `POST /catalog/criteria/{id}/versions`, `PATCH /catalog/versions/{id}`, `POST /catalog/versions/{id}/reviews`, `/publish`, `/retire` (C) | Nội dung và nguồn, review đúng revision → draft/published/retired. Publish thất bại nếu review không còn khớp draft. |
| UC08a | `GET/PUT /goals/{id}/reminder`, `GET /checkpoints`, `GET /reminders/{id}/deliveries` (O) | Lịch, timezone, trạng thái và opt-in → preference/ETag và trạng thái bàn giao. Đường quay lại kiểm tra quyền ở lần mở. Scheduler gọi handler nội bộ. |
| UC09 | `POST /exports`, `GET /exports/{id}`, `GET /exports/{id}/download`, `POST /deletion-previews`, `POST /deletion-requests`, `GET /deletion-requests/{id}` (O) | Phạm vi export hoặc xác nhận xóa đúng target → status `202` cho tác vụ dài. Download kiểm tra owner, hạn và nguồn đã xóa. Sau xóa account, chỉ có receipt trạng thái tối thiểu nếu dùng cơ chế riêng, không dùng lại phiên đã thu hồi. |
| UC10 | Endpoint evidence UC02 với `sourceKind=reflection` hoặc `reported_opinion` (O) | Lưu provenance, nguồn và giới hạn của lời thuật lại như một revision. |
| UC11 | `POST /personal-criteria`, `POST /personal-criteria/{id}/versions`, `GET /personal-criteria/{id}/versions` (O) | Điều kiện và nguồn riêng → phiên bản theo owner, có thể chọn trong UC01. |

`GET /goals` và `GET /goals/{id}/actions` dùng chung quy ước phân trang và bộ lọc trạng thái. Khi người dùng ra lệnh hoàn thành action, endpoint transition nhận cùng body subrecord `result` hoặc `resultId` đã lưu, rồi kiểm tra phạm vi trước khi commit. Với xóa tài khoản, phản hồi tại thời điểm xác nhận là receipt cuối của phiên. Đề xuất RP10 dùng receipt riêng giới hạn ở trạng thái xử lý nếu cần truy cập sau khi thu hồi phiên. Quyền xem receipt không mở quyền truy cập tài khoản.

Response chuẩn gồm `201` cho resource tạo đồng bộ, `200` khi đọc/cập nhật và `202` khi đã ghi tác vụ dài. `401` cho thiếu phiên hợp lệ, `403` cho thiếu quyền chức năng, `404` cho tài nguyên riêng không được phép biết, `409` cho xung đột trạng thái hoặc idempotency, `412` khi `If-Match` lỗi thời, `422` cho input nghiệp vụ không hợp lệ, `429` cho vượt giới hạn có thể thử lại và `503` khi dịch vụ tạm unavailable. Lỗi từ provider sau admission đi vào trạng thái run để UI đọc. Trước khi gửi lại thao tác đã xác nhận lỗi cuối, UI tạo khóa mới cho intent mới.

Ví dụ yêu cầu inference. Header `Idempotency-Key` là hợp đồng ứng dụng. Service tự lấy method version và tính deadline từ submit. Scope trả lại cho UI tránh nhập nhằng dữ liệu được nhận.

```http
POST /api/v1/goals/g1/inference-runs
Content-Type: application/json
Idempotency-Key: 3cba3a82-5eeb-42ca-896f-e5ffa19cd07f

{"taskKind":"assessment","goalRevisionId":"gr3","evidenceRevisionIds":["er8"],"criterionVersionIds":["cv2"]}
```

```http
HTTP/1.1 202 Accepted
Location: /api/v1/inference-runs/r1
Content-Type: application/json

{"id":"r1","state":"pending","acceptedScope":{"goalRevisionId":"gr3","evidenceRevisionIds":["er8"],"criterionVersionIds":["cv2"]},"deadlineAt":"2026-12-17T10:10:00Z"}
```

`GET` theo `Location` trả `{id,state,reason,deadlineAt,resultRefs}`. Ví dụ lỗi sửa cạnh tranh trả `412` và problem type `stale-revision`. UI tải lại bản mới và cho owner so lại thay đổi. Mỗi status response được lọc theo quyền hiện tại, kể cả khi client đang dùng receipt cũ.

### Correlation ID và logging

API tạo một UUID mờ cho mỗi HTTP request tại middleware đầu vào và trả header `X-Correlation-ID` trên mọi phản hồi do ứng dụng tạo, kể cả lỗi xác thực, validation và lỗi bất ngờ. API tạo lại ID ở biên truy cập công khai để log có định danh đáng tin cậy. Problem Details lặp ID trong trường `correlationId` để người dùng có thể cung cấp khi báo lỗi.

Khi trả `202`, giao dịch lưu `originCorrelationId` cùng job. Log nhận việc, retry và hoàn tất gắn mã gốc, `jobId` và số attempt. Polling và replay idempotent có correlation ID mới, còn job hoặc run đã tạo giữ nguyên ID nghiệp vụ. `Idempotency-Key` chỉ dùng nhận diện thao tác gửi lại. Log dùng trường có cấu trúc như mã route, trạng thái, thời lượng và mã lỗi. Loại bỏ nội dung minh chứng, prompt, token xác thực và thông tin email. Khi cần trace xuyên dịch vụ, cân nhắc `traceparent` theo [W3C Trace Context](https://www.w3.org/TR/trace-context/). `X-Correlation-ID` là quy ước của ứng dụng.

### Payload, phản hồi và lỗi đại diện

Các trường và mã sau là ví dụ thiết kế theo từng nhóm UC. Quy tắc HTTP, phân trang, quyền và điều kiện phiên bản ở trên áp dụng chung cho các endpoint liên quan. Cột lỗi ghi HTTP status và mã ổn định mà UI có thể dùng.

| UC và thao tác | Request minh họa | Response thành công | Lỗi đặc trưng |
| --- | --- | --- | --- |
| UC00 · `POST /recoveries` | `{"email":"owner@example.test"}` | `202 {"state":"requested"}` với cùng hình thức cho mọi địa chỉ hợp lệ | `422 invalid_input`, `429 rate_limited`. Bước confirm dùng recovery challenge và trả `422 invalid_recovery_challenge` khi không hợp lệ. |
| UC01 · `POST /goals` | `{"title":"Cải thiện kiểm thử","skillContext":"API","criterionVersionIds":["cv2"]}` | `201 {"id":"g1","revisionId":"gr1","state":"active"}` và ETag | `409 criterion_retired`, `422 invalid_goal` |
| UC02 · `PATCH /evidence/e1` | `If-Match: "e1-r8"`, `{"text":"Kết quả kiểm thử mới","contribution":"Tự viết fixture"}` | `200 {"id":"e1","revisionId":"er9"}` và ETag mới | `404 resource_not_found`, `412 stale_revision` |
| UC03 · `POST /goals/g1/inference-runs` | Payload đầy đủ ở ví dụ trên, kèm `Idempotency-Key` | `202`, `Location`, run và scope đã nhận | `409 idempotency_conflict`, `409 budget_unavailable`, `422 invalid_scope`, `429 admission_limited` |
| UC04 · `POST /goals/g1/priorities` | `{"gapId":"gap-r3-a1","expectedPriorityId":null,"reason":"R3 còn thiếu giải thích về ca kiểm thử biên trên."}` | `201`, gồm `goalId`, `priority` với ID, căn cứ và lý do đã lưu, cùng `basePlanRevisionId` | `409 assessment_changed / priority_changed / idempotency_conflict`, `422 invalid_priority` |
| UC05 · `POST /actions/a1/transitions` | `If-Match: "a1-r2"`, `{"event":"complete","result":{"note":"Đã thêm hai ca lỗi"}}` | `200 {"id":"a1","state":"completed","resultId":"ar3"}` | `409 invalid_transition`, `412 stale_revision`, `422 result_required` |
| UC06 · `POST /goals/g1/reviews` | `{"resultIds":["ar3"],"obstacles":"Thiếu thời gian","nextChoice":"revise_plan"}` | `201 {"id":"rv1","goalId":"g1","nextChoice":"revise_plan"}` | `404 resource_not_found`, `422 invalid_review` |
| UC07 · `POST /catalog/versions/cv2/publish` | `If-Match: "cv2-r4"`, `{"reviewId":"cr9"}` | `200 {"id":"cv2","status":"published"}` | `403 catalog_permission_required`, `409 catalog_review_required`, `412 stale_revision` |
| UC08a · `PUT /goals/g1/reminder` | `If-Match: "rem1-v2"`, `{"localDueAt":"2026-12-21T19:00:00","timezone":"Asia/Bangkok","emailOptIn":false,"state":"enabled"}` | `200 {"id":"rem1","scheduleVersion":3,"dueAt":"2026-12-21T12:00:00Z","emailOptIn":false,"state":"enabled"}` | `412 stale_revision`, `422 invalid_schedule` |
| UC09 · `POST /exports` hoặc `POST /deletion-requests` | Export `{"scope":"account"}`. Xóa `{"previewId":"dp1","confirmed":true}` | `202 {"id":"ex1","state":"pending"}` hoặc `202 {"id":"del1","state":"processing"}` kèm `Location`. Xóa account thu hồi phiên và dùng receipt riêng nếu chốt theo dõi sau xác nhận. | `409 deletion_preview_changed`, `422 confirmation_required`. Download đã hết hạn trả `410 export_expired` sau khi xác minh owner. |
| UC10 · `POST /goals/g1/evidence` | `{"sourceKind":"reported_opinion","text":"Người hướng dẫn đề nghị thêm kiểm thử","sourceRef":"mentor feedback"}` | `201 {"id":"e2","revisionId":"er1","sourceKind":"reported_opinion"}` | `422 invalid_provenance` |
| UC11 · `POST /personal-criteria` | `{"title":"Kiểm thử lỗi","conditions":["Hai tình huống lỗi có assertion"],"sources":["Ghi chú dự án"]}` | `201 {"id":"pc1","versionId":"pcv1","scope":"personal"}` | `422 invalid_criterion` |

Ví dụ phản hồi khi sửa dựa trên phiên bản cũ. `type` là URI reference do ứng dụng định nghĩa, `code` và `correlationId` là trường mở rộng của [RFC 9457 §3.2](https://www.rfc-editor.org/rfc/rfc9457.html#section-3.2).

```http
HTTP/1.1 412 Precondition Failed
Content-Type: application/problem+json
X-Correlation-ID: 8bbad51a-5f26-4a36-9ff6-625c94ed37f2

{"type":"/problems/stale-revision","title":"Dữ liệu đã thay đổi","status":412,
 "code":"stale_revision","correlationId":"8bbad51a-5f26-4a36-9ff6-625c94ed37f2"}
```

Ví dụ polling đọc thành công một run đã timeout. UI xử lý `state` và `reason` trong payload của HTTP `200`. Header correlation của lần poll theo quy tắc chung.

```json
{"id":"r1","state":"failed","reason":"timed_out","deadlineAt":"2026-12-17T10:10:00Z","resultRefs":[]}
```

**Bàn giao sang implementation.** Hai endpoint tạo và xem job nhận định đã có [OpenAPI](../../contracts/assessment/openapi.yaml) và [fixture dùng chung](../../contracts/assessment/fixture.json). Fixture ghim các revision đã chọn, kể cả revision quyết định đối sánh. Phản hồi polling trả trạng thái riêng với kết quả nghiệp vụ và chỉ trả tham chiếu còn quyền. Xem [hướng dẫn](../../contracts/assessment/README.md) để ghép frontend, backend và worker theo SD04b/SD04c. Swagger UI, sinh client và kiểm thử với ứng dụng thuộc bước implementation.

**UC04 → UC05.** [OpenAPI và fixture R3](../../contracts/uc04/README.md) cụ thể hóa đọc khoảng trống, lưu ưu tiên và lưu một bước từ bản nháp. `gapId` do API cấp, bất biến theo nhận định và điều kiện. Bản nháp giữ `priorityId` cùng phiên bản kế hoạch làm mốc. Hai POST so sánh con trỏ hiện hành và trả `409` nếu căn cứ, ưu tiên hoặc kế hoạch đã đổi. Hủy bản nháp không gửi thao tác ghi. Cả hai POST dùng khóa gửi lại riêng theo operation.

**UC03-A03.** `POST /assessments/{id}/disputes` nhận `reason` và `reviewTarget`, cùng `Idempotency-Key`. Giao dịch lưu `AssessmentDispute(id, assessmentId, ownerId, reason, reviewTarget, createdAt)` và biên nhận, giữ nguyên nhận định gốc. Phản hồi `201` trả mã phản biện, nhận định gốc và tham chiếu quay về đúng minh chứng hoặc đối sánh. Nhận định lịch sử còn quyền đọc vẫn có thể được phản biện. Việc ghi phản biện không xác minh năng lực hay chạy lại inference. [OpenAPI và fixture](../../contracts/uc03-dispute/README.md).

**Hợp đồng đề xuất, 22/12/2026.** [Danh mục contract](../../contracts/README.md) có thêm 29 thao tác ở bản 0.1.0, chờ Khánh review. Những thao tác chưa viết và chỗ UI khác tài liệu nằm ở [PENDING](../../contracts/PENDING.md).

## 4. Đi thử hợp đồng trước khi chốt

| Ca | Kết quả kỳ vọng |
| --- | --- |
| Chọn criterion v2, gửi evidence r8 rồi sửa sang r9 trước khi model trả | Run vẫn trỏ r8. Kết quả đã có không được đọc là current sau ack sửa. Output mới chỉ được lưu historical nếu r8 còn truy cập hợp lệ. |
| Xóa r8 khi run đang pending hoặc export đã sẵn sàng | Sau ack, chặn hiển thị, tái sử dụng và tải. Job cleanup truy ngược mọi output phụ thuộc. Restore từ backup cũ áp lại marker trước khi mở. |
| Double submit cùng khóa, rồi restart sau claim | Có một run và reservation. Claim mới có generation mới. Claim cũ không commit, mọi attempt được tính vào hạn/chi phí. |
| Hai tab sửa một action và cùng đánh dấu hoàn thành | Một bản ghi theo ETag thắng. Yêu cầu còn lại nhận `412`. Trạng thái complete chỉ commit cùng result hợp lệ. |
| Đổi email opt-in ngay trước handoff hoặc provider trả timeout | Preflight đọc trạng thái mới. Khi bàn giao không rõ kết quả, giữ unknown và đối soát theo hợp đồng. |
| Owner B hoặc catalog operator truy vấn job, file export hoặc evidence của owner A | API trả lỗi mà không lộ thông tin tài nguyên. Ràng buộc DB từ chối liên kết riêng tư khác owner. |

**Điểm pair review.** Chốt cách tách revision, snapshot và current pointer. Chốt ranh giới giao dịch khi admission, claim, finalize và xóa. Chốt hợp đồng HTTP và phạm vi status mà UI được đọc. RP11 tiếp tục schema payload inference, locator chi tiết và policy chọn ngữ cảnh. RP12 chốt màn hình và hành vi polling/re-entry. RP13 xác minh cơ chế DB và auth/provider cụ thể. Nhắc mở lại Sequence theo [D31](../../docs/decisions/d31.md#reminder-and-re-entry) khi các đầu vào của từng luồng đủ rõ.
