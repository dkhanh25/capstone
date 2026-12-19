---
type: "Peer Review Entry"
title: "Bắt đầu review tại đây"
description: "Baseline RP07 và 35 diagram RP08 đang sẵn sàng review qua bản compile theo D30."
tags: ["handoff", "RP07"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D27", "resource": "/docs/decisions/d27.md", "title": "Latest approved direction"}]
---

# Bắt đầu review tại đây

**Checkpoint: RP11 đã duyệt theo D34. RP12 là bước tiếp theo.** AD đã được xem. Sequence chờ chốt kiến trúc và các hợp đồng liên quan theo [D31](docs/decisions/d31.md). Xem [thiết kế RP11](report/research/rp11-inference.md). Đây là repo tài liệu requirement/design đang phát triển, chưa có phần mềm được hiện thực hoặc benchmark chứng minh đạt target.

Sản phẩm hỗ trợ người phát triển kỹ năng Software Engineering liên kết mục tiêu/context → evidence → nhận định có căn cứ và giới hạn → hành động khả thi → result/review → điều chỉnh và tiếp tục. Không giới hạn ở sinh viên chuẩn bị thực tập; không cấp chứng nhận năng lực. Cá nhân hóa theo mục tiêu, đầu vào và lịch sử của từng người.

## Đọc theo thứ tự

| Đọc | Tài liệu | Mục đích |
| --- | --- | --- |
| 1 | [Quyết định đã chốt](docs/decisions/approved-direction.md) | Phân biệt hướng người dùng đã duyệt với ý tưởng/giới hạn cũ. |
| 2 | [RP04](report/research/rp04-functional-requirements.md) | Đủ 15 FR/82 AC; FR14 import tự động không chọn. |
| 3 | [RP05](report/research/rp05-catalog-rubric.md) | Task depth khác evidence support; catalog có nguồn nhưng không giả làm chuẩn ngành. |
| 4 | [RP06](report/research/rp06-quality-requirements.md) | 9 NFR/42 AC, workload và cách đo; target là baseline, chưa là kết quả. |
| 5 | [RP07](report/research/rp07-use-cases.md) và [ảnh use case](report/images/use-cases/index.md) | 12 nhóm UC/108 bước, happy path/thay thế/lỗi. |
| 6 | [Traceability](report/requirement-traceability.md) | Đối chiếu FR/AC → UC/bước → nghĩa vụ design/test. |
| 7 | [RP08: review bản compile](report/research/rp08-diagram-review.md), [ảnh](report/images/rp08/index.md) và [coverage bước/AC](report/research/rp08-coverage.md) | Activity/sequence/state/domain, Q1–Q4 và worksheet pending. |
| 8 | [Coverage](docs/project/report-completeness.md) | Biết mục nào được duyệt, mục nào mới có nội dung và mục nào chưa làm. |

## Cần bạn review gì?

- Có điểm mơ hồ hoặc thiếu nhánh khiến developer không biết hệ thống phải phản hồi thế nào không? Ghi cụ thể mã UC/bước/AC và counterexample.
- Chu trình UC03 → UC05 → UC06 có giữ quyền quyết định của user, phân biệt lỗi AI với thiếu minh chứng, và quay lại được khi không upload mới không?
- UC09 xóa/export, UC07 quyền catalog và UC08a nhắc review có xung đột với privacy/currentness không?
- Các NFR có điều kiện đo rõ và có khả thi với nguồn lực đồ án không? Nếu cần giảm sau implementation, giữ target cũ, kết quả và lý do theo D25.
- Citation có thực sự hỗ trợ claim, hay đang dùng nguồn để hợp thức hóa một quyết định do nhóm tự chọn?

## Chưa được xem là hoàn tất

RP08 đã có 11 activity, 11 sequence, 9 state và 4 domain view nhưng chưa được người dùng duyệt. Nguồn ký pháp và checklist review bản compile đã chuẩn bị; [D29](docs/decisions/d29.md) giữ rationale cho các lựa chọn được dùng theo D30. Architecture, data/API, inference chi tiết, UI, stack và triển khai chưa chốt. Catalog còn 23 task ứng viên phải hoàn thiện/review trước publish; chưa có ground truth độc lập, model run, usability test hoặc restore drill. Những heading/hình phác thảo cũ trong report không chứng minh các milestone này đã hoàn tất.

Báo cáo hiện hành: [main.tex](report/main.tex). Khi đưa lên Prism, upload bốn PNG `images/use-cases/` và 61 PNG `images/rp08/` với đúng đường dẫn như [hướng dẫn ảnh RP08](report/images/rp08/index.md), cùng các asset hiện có. Không cần SVG để compile. Repo không chứa PDF report đã compile ở checkpoint này.

Góp ý bằng PR hoặc trao đổi với chủ dự án; reviewer chưa được chỉ định. Không coi một đề xuất review là thay đổi scope tự động. [Handoff chi tiết](docs/project/handoffs/rp07-peer-review.md).


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](docs/governance/activity-diagram-standard.md).
