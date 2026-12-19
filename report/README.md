---
type: "Report Guide"
title: "Tài liệu báo cáo đồ án"
description: "Tài liệu báo cáo đồ án."
tags: ["README.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"id": "TEX1", "resource": "/report/main.tex", "title": "LaTeX report source populated on 2026-11-01"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "Current user documentation instructions"}]
---

# Tài liệu báo cáo đồ án

[main.tex](main.tex) là nguồn LaTeX duy nhất của báo cáo hoàn chỉnh, giữ khả năng copy nguyên tệp lên Prism. Chỉnh trực tiếp trong tệp này; logo, sơ đồ hiện có và bibliography đã nhúng. Sprint chia việc thực hiện, không chia phiên bản hay thu nhỏ phạm vi báo cáo.

Bắt đầu với [execution plan](execution-plan.md): RP00–RP08 hoàn thiện yêu cầu, RP09–RP15 thiết kế và cách kiểm chứng/triển khai dự kiến, RP16 rà soát tính nhất quán và học thuật. Chưa hiện thực ứng dụng trong lượt chuẩn bị này.

## Bố cục đích

| Chương | Nội dung |
| --- | --- |
| 1. Giới thiệu | Bối cảnh, giải pháp liên quan, vấn đề, mục tiêu, phạm vi |
| 2. Phân tích hệ thống | Stakeholder/actor, nghiệp vụ, FR/NFR, UC, activity/sequence, mô hình miền |
| 3. Thiết kế hệ thống | Kiến trúc, dữ liệu, AI/inference, API, UI và lỗi |
| 4. Lựa chọn công nghệ và quyết định | Driver, phương án, nguồn, đánh đổi và lý do |
| 5. Hiện thực hệ thống | Hoàn thiện sau khi triển khai thật |
| 6. Kiểm thử và đánh giá | Thiết kế giao thức trước, kết quả thực đo sau |
| 7. Triển khai và vận hành | Thiết kế trước, cấu hình/hướng dẫn đã kiểm chứng sau |
| 8. Kết luận | Đối chiếu mục tiêu với kết quả, hạn chế và hướng phát triển |

Khung chương đã có; không đồng nghĩa nội dung đã chốt hay sẵn sàng nộp. Giữ thông tin bìa/phân công người dùng đã sửa; hoàn thiện abstract/danh mục và kết luận theo nội dung thật. Theo [D16](../docs/decisions/d16.md), trợ lý chỉ kiểm tra nguồn, không compile/render hoặc cài/tải toolchain LaTeX. Người dùng tự compile và xem PDF trên Prism.

## Hình ảnh khi chuyển lên Prism

Đồ họa TikZ hiện có đã nhúng trong main.tex. Nếu thêm ảnh ngoài, đặt trong report/images theo nhóm và tên mô tả, giữ đường dẫn tương đối và báo từng tệp cần upload. Lượt RP01 này không thêm ảnh ngoài.

## Review hiện tại

[RP04](research/rp04-functional-requirements.md) đã duyệt với 15 FR trong scope, 1 không chọn và 82 AC. Các record chuẩn, bản VI đầy đủ trong main.tex và [traceability](requirement-traceability.md) cùng ngữ cảnh RP04; bản cũ ở [history](../docs/requirements/history/index.md). RP04 đã được người dùng duyệt theo D21; không đồng nghĩa implemented. RP05 ngữ nghĩa được duyệt theo D23; RP06 chất lượng đã duyệt baseline theo D25; RP07 ca sử dụng đã duyệt theo D27; RP08 được mở lại theo D28; [35 diagram](research/rp08-diagram-review.md) sẵn sàng review qua bản compile theo D30.

## Theo dõi độ đầy đủ

Theo [D18](../docs/decisions/d18.md), requirement/design/diagram phải đủ cho phạm vi team chốt, độc lập với implementation. [Sổ artifact](../docs/project/report-completeness.md) ghi trạng thái và điều kiện hoàn thành; phần chưa hiện thực vẫn phải được đặc tả/thiết kế và báo đúng giới hạn.

## Tài liệu làm việc

- [Đối chiếu báo cáo mẫu](sources/examples/reference-report-guide.md): chương/trang và giới hạn tham khảo, không sao chép nghiệp vụ/công nghệ.
- [Chính sách nguồn học thuật](../docs/references/academic-reference-policy.md): không dùng kickoff, chat, baseline, code cá nhân hay kế hoạch nội bộ làm authority học thuật.
- [Roadmap](../docs/project/report-roadmap.md) và [câu hỏi còn mở](../docs/project/open-questions.md).
- [Kho nguồn nội bộ](sources/index.md) giữ provenance; [nghiên cứu](research/index.md) giữ biểu mẫu.
- [Bản elicitation](requirement-elicitation.md), [traceability](requirement-traceability.md) và các baseline cũ là đầu vào lịch sử cần đồng bộ ở milestone tương ứng.

Các FR/NFR cuối cùng chưa được tái chốt trong lượt lập kế hoạch. Phân biệt giả thuyết, đề xuất, quyết định và kết quả thật trong mọi chương.


Current checkpoint: [RP07 approved use cases](research/rp07-use-cases.md); [RP08: 35 analysis diagrams ready for compiled-report review under D30](research/rp08-diagram-review.md). Start at [REVIEW.md](../REVIEW.md). main.tex uses four RP07 PNGs in [images/use-cases](images/use-cases/index.md) and 61 RP08 report PNGs in [images/rp08](images/rp08/index.md); upload both sets to Prism preserving relative paths and existing assets. SVG alternatives and editable sources are included. No report compilation performed.


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](../docs/governance/activity-diagram-standard.md).
