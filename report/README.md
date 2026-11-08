---
type: "Report Guide"
title: "Tài liệu báo cáo đồ án"
description: "Tài liệu báo cáo đồ án."
tags: ["README.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-08T17:22:54.039Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "TEX1", "resource": "/report/main.tex", "title": "LaTeX report source populated on 2026-11-01"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "Current user documentation instructions"}]
---

# Tài liệu báo cáo đồ án

[main.tex](main.tex) là nguồn LaTeX hiện hành cho [phạm vi nguyên mẫu 1.1](../docs/requirements/baseline-v1-1.md). Chỉnh trực tiếp trong tệp này và dán toàn bộ nội dung vào Prism. Logo, sơ đồ và tài liệu tham khảo đã được nhúng. Chạy build tự động hoặc ít nhất hai lượt để cập nhật mục lục và tham chiếu.

## Bố cục và trạng thái

| Phần | Nội dung và cách tiếp tục |
| --- | --- |
| Bìa, mục lục và phân công | Theo mẫu seminar. Điền thông tin chưa xác nhận ở THÔNG TIN BÌA và PHÂN CÔNG. |
| 1. Tìm hiểu yêu cầu | Bài toán, cách khai thác, ca sử dụng, rubric BE01/BE02/BE07 và điều kiện nghiệm thu. |
| 2. Mô hình hóa hệ thống | Luồng hoạt động, trình tự rà soát, các khái niệm và quan hệ miền. Sơ đồ lớp triển khai cần dựa trên mã nguồn thực tế. |
| 3. Thiết kế kiến trúc | Phương án inference, đầu vào tái sử dụng, lỗi/phiên bản và phương pháp đo. Bổ sung lược đồ dữ liệu, giao diện và hạ tầng theo quyết định thiết kế. |
| 4–5. Hiện thực theo giai đoạn | Đã nêu đề xuất cho thử nghiệm kỹ thuật đầu tiên. Điền phần đã triển khai, cách tái hiện và bằng chứng kiểm thử khi có. |
| 6. Nội dung chuyên sâu | Bổ sung thiết kế hoặc đánh giá phù hợp với những gì nhóm thực sự xây dựng và đo được. |
| 7–8. Mã nguồn, demo và hướng dẫn thực thi | Điền liên kết, cấu hình, lệnh chạy và kịch bản demo đã xác nhận. |
| Lời cảm ơn và tài liệu tham khảo | Điền lời cảm ơn theo hỗ trợ thực tế. Nguồn trích dẫn được khai báo trực tiếp trong LaTeX. |

## Tài liệu đối chiếu

- [Thiết kế inference](../docs/architecture/inference-prototype.md) và [kho tri thức kỹ thuật](../docs/index.md).
- [Nghiên cứu và biểu mẫu](research/index.md).
- [Nguồn gốc, bản trích và bằng chứng](sources/index.md).
- [Bản tìm hiểu yêu cầu 1.0](requirement-elicitation.md), [ma trận truy vết 1.0](requirement-traceability.md) và [phụ lục 1.0](appendices/index.md) phục vụ đối chiếu lịch sử.

Các đề xuất thiết kế, giả thuyết nghiên cứu và kết quả thực đo cần được ghi rõ trạng thái trong báo cáo.
