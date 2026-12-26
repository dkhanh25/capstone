---
type: "Project Plan"
title: "M1 implementation plan"
description: "Pull request order, per-ticket workflow, schema and pitfalls for the first backend slice with the fake AI adapter."
tags: ["planning", "backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-25T09:00:00+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "TICKETS", "resource": "/docs/project/tickets.md", "title": "Backend tickets"}, {"id": "D39", "resource": "/docs/decisions/d39.md", "title": "Approved contract choices"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}, {"id": "RP11", "resource": "/report/research/rp11-inference.md", "title": "Inference design"}]
---

# Plan code M1

**Đã xong ngày 26/12.** Giữ file này vì quy trình và các chỗ dễ sai vẫn dùng cho ticket sau.

Phạm vi và AC của từng ticket nằm ở [tickets](tickets.md#m1). File này ghi thứ tự, cách làm và các chỗ dễ sai. Nam làm cả M1, kể cả worker KH-01 (Nam quyết định ngày 25/12).

## Thứ tự

Từ BE-07, các ticket còn lại của M1 nằm chung nhánh `feat/m1-assessment-flow`, mỗi ticket một commit, xong hết mới mở một PR (Nam quyết định ngày 25/12).

| PR | Ticket | Cần xong trước |
| --- | --- | --- |
| 1 | BE-03 và nền chung | — |
| 2 | BE-04 | PR 1 |
| 3 | BE-05 | PR 2 |
| 4 | BE-11a: thêm bước thủ công, đọc danh sách bước | PR 2 |
| 5 | BE-06 | PR 3 |
| 6 | BE-07 | PR 5 |
| 7 | KH-01: worker với AI giả lập | PR 6 |
| 8 | BE-08, BE-12 | PR 6 |
| 9 | BE-09, BE-10 | PR 6 |
| 10 | BE-11b: lưu bước từ ưu tiên | PR 4, PR 9 |
| 11 | BE-13 | PR 7, PR 8, PR 10 |

M2 đã làm xen kẽ và xong ngày 26/12. Những thứ còn thiếu để demo trên web nằm ở [thứ tự làm tiếp](tickets.md#thứ-tự-làm-tiếp).

## Quy trình cho mỗi PR

1. **Chuẩn bị.** Tạo nhánh từ `main`. Đọc contract, fixture và AC. Liệt kê các ca: thành công, từng mã lỗi, người khác truy cập, gửi lại, hai người ghi cùng lúc.
2. **Code.** Migration → entity → repository → service → controller. Chỉ thêm thứ ticket này cần.
3. **Test.** Mỗi ca ở bước 1 có một test. Response phải khớp OpenAPI. Tên test nói hành vi, có mã AC khi áp dụng.
4. **Sửa lỗi.** Chạy riêng test hỏng, tìm nguyên nhân rồi sửa code. Không nới test để qua. Lỗi tìm được ngoài test thì thêm test trước khi sửa.
5. **Dọn.** Đọc lại toàn bộ diff: bỏ code thừa, tên rõ nghĩa, không comment, không log nội dung riêng tư.
6. **Kiểm tra cuối.** `./mvnw verify` qua hết, rồi đi qua [danh sách hoàn thành](../backend/api-slice.md#definition-of-done).
7. **Ghi lại.** Đổi trạng thái ticket, thêm một dòng vào log, rồi mở PR.

Merge bằng squash để `main` gọn, mỗi PR một commit. Merge vào `main` là deploy thật. Migration đã merge thì không sửa, chỉ thêm file mới.

## Đã chốt cho M1

- Nam viết cả bảng `job`, vòng lặp worker và phần ghi kết quả.
- Văn bản để tính vị trí trích dẫn: đổi xuống dòng về `\n`, chuẩn Unicode NFC, mỗi dòng có chữ là một đoạn.
- Lượt phân tích chỉ nhận phiên bản hiện hành của mục tiêu và minh chứng, và chỉ nhận tiêu chí `target`. Sai thì trả `422 invalid_scope`.
- Mỗi người có tối đa 2 lượt đang chờ, vượt thì `429 admission_limited`. Con số để trong cấu hình.

## Chỗ dễ sai

**Nền chung**
- Jackson mặc định nhận `15.5` thành `15` và `5` thành `"5"`. Phải tắt.
- ID trong body không đúng dạng UUID vẫn hợp lệ theo contract, nên là `404`, không phải `422`.

**BE-03**
- Dữ liệu SWE-TST-02 chưa được rà soát, nên chỉ nạp ở profile `dev`, không đặt trong `db/migration`.

**BE-04.** Bảng: `account`, `goal`, `goal_revision`, `goal_criterion`.
- `PATCH` phải phân biệt trường bị bỏ trống với `null`. `Optional` không phân biệt được. Dùng kiểu `Change<T>` có deserializer riêng, trả giá trị khác nhau cho `getAbsentValue` và `getNullValue`.
- Gửi lại phải trả `ETag` ban đầu, nên lưu `ETag` cùng biên nhận.

**BE-05.** Bảng: `evidence`, `evidence_revision`, `goal_evidence`.
- Giới hạn 20.000 tính theo code point, `@Size` đếm sai.
- `invalid_provenance` chỉ trả khi mọi trường sai đều thuộc nhóm link, nguồn, ngày.
- Ngày rỗng `""` phải bị từ chối, không đọc thành `null`. Request giữ ngày ở dạng chữ và kiểm bằng `@ObservedDate`, nhờ vậy lỗi chỉ đúng trường.
- "Không ở tương lai" tính theo UTC+14. Tính theo UTC thì trước 7 giờ sáng ở Việt Nam, ngày hôm nay bị từ chối.

**BE-06.** Bảng: `inference_run`, các bảng đầu vào đã ghim, `job`, `budget_period`, `budget_reservation`.
- Chưa có bảng mapping, nên `mappingDecisionIds` khác rỗng trả `404`. Test thay `md1` trong fixture bằng `[]`.
- Báo worker sau khi commit, không phải trong giao dịch. BE-06 phát `JobQueued`, KH-01 nghe bằng `@TransactionalEventListener`.

**BE-07.** Bảng: `assessment`, kết quả theo tiêu chí, kết quả theo điều kiện, trích dẫn. Không cần bảng slot: chỉ mục duy nhất trên các dòng `current` theo `(goal_id, criterion_id)` đã chặn trùng.
- `gapId` là ID của dòng điều kiện chưa đạt.
- Ghi kết quả: khóa dòng mục tiêu để hai lượt không ghi cùng lúc, rồi khóa `for share` minh chứng, sau đó mới so phiên bản. Sửa mục tiêu hoặc minh chứng: khóa dòng gốc trước (`findForUpdate`), rồi mới đánh dấu `stale`. Sai thứ tự thì nhận định cũ vẫn hiện là `current`.
- Sửa minh chứng làm cũ mọi kết quả của lượt đã dùng nó. Đổi `skillContext` làm cũ tất cả. Đổi một tiêu chí `target` chỉ làm cũ kết quả của tiêu chí đó. Đổi tên, thời gian hoặc trạng thái mục tiêu thì không.

**KH-01**
- Nhận job và hoàn tất là hai giao dịch ngắn. Không giữ khóa hay kết nối trong lúc gọi AI.
- Phần hoàn tất gọi `AssessmentService.record` trong cùng giao dịch. Hàm này kiểm tra tham chiếu, tự trích đoạn, tự tính mức hỗ trợ và độ mới. `InvalidAssessmentException` nghĩa là `invalid_output`.
- `AnswerChecker` kiểm tra từng câu trả lời ngay sau khi gọi để còn kịp hỏi lại. `AssessmentService.record` vẫn kiểm tra lại lần cuối.
- Khóa theo thứ tự `job` → `inference_run` → `goal` → `evidence`. BE-08 phải theo thứ tự này.

**BE-08, BE-12**
- Hủy phải chuyển luôn `job` sang `dead`, nếu không worker vẫn nhận và gọi AI cho lượt đã hủy.
- Hủy và hoàn tất tranh nhau ở dòng `job`: ai cập nhật trước thì thắng, bên kia không ghi gì. Hủy không trúng dòng nào thì đọc lại trạng thái thật.
- Trong M1, `reviewTarget: mapping` luôn trả `422 mapping_review_unavailable`, và khóa gửi lại không bị dùng mất. Phần này nằm ở `DisputeServiceImpl`, đổi khi có BE-21.

**BE-10, BE-11.** Bảng: `goal_workspace`, `priority_selection`, `plan_revision`, `plan_action`, `action`, `action_revision`.
- `goal_workspace` giữ con trỏ ưu tiên và kế hoạch, tạo ở BE-11a. Để trên `goal` thì chọn ưu tiên sẽ đổi `ETag` của mục tiêu và gây `412` oan.
- Khóa dòng `goal_workspace` rồi mới so con trỏ dự kiến. Dòng này được tạo khi lưu bước đầu tiên.
- `gapId` chính là mã của kết quả điều kiện, nên khoảng trống không có bảng riêng. Lý do gợi ý là câu mẫu theo loại, không do AI viết.
- Con trỏ ưu tiên đã nằm trong `goal_workspace` từ BE-10. `GoalWorkspaceRepository.lockOrCreate` khóa dòng này cho cả ưu tiên lẫn kế hoạch. Nguồn ưu tiên nằm ở `action.source_priority_id` và không đổi sau khi lưu. `stateReason` và `latestResult` đang là `Void` trong response, đổi kiểu khi ticket tương ứng cần.
- Hai API lưu bước dùng chung `PlanServiceImpl.appendStep`, khóa gửi lại tách riêng.
- `estimatedMinutes` trống thì bỏ khỏi response, contract không cho `null`. `latestResult` là `null` tới BE-18.
