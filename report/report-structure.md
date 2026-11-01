---
type: "Report Guide"
title: "Khung cấu trúc báo cáo"
description: "Khung cấu trúc báo cáo."
tags: ["report-structure.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T10:12:12Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "TEX1", "resource": "/report/main.tex", "title": "LaTeX report source populated on 2026-11-01"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "Current user documentation instructions"}]
---

# Khung cấu trúc báo cáo

Theo xác nhận của người dùng ngày 18/10/2026, báo cáo có sẵn chỉ là nội dung giữ chỗ từ dự án cũ. Tài liệu này giữ lại **cấu trúc trình bày**; không kế thừa nội dung nghiệp vụ, công nghệ, nhân sự, hình, ví dụ, chỉ tiêu hoặc liên kết của dự án cũ.

## Cách đi qua khung LaTeX

Mở [main.tex](main.tex) để compile toàn bộ và xem thứ tự các phần. Chương tìm hiểu yêu cầu đã có nội dung theo baseline 1.0, chia thành `01a`–`01e`; các phần 02–09 vẫn giữ đề mục/chú thích chờ:

| Phần | Tệp cần sửa |
| --- | --- |
| Tìm hiểu yêu cầu | [01-requirement-elicitation.tex](sections/01-requirement-elicitation.tex) |
| Mô hình hóa | [02-system-modeling.tex](sections/02-system-modeling.tex) |
| Kiến trúc | [03-architectural-design.tex](sections/03-architectural-design.tex) |
| Hiện thực giai đoạn 1 | [04-implementation-phase-1.tex](sections/04-implementation-phase-1.tex) |
| Hiện thực giai đoạn 2 | [05-implementation-phase-2.tex](sections/05-implementation-phase-2.tex) |
| Nội dung chuyên sâu | [06-advanced-topics.tex](sections/06-advanced-topics.tex) |
| Mã nguồn và demo | [07-source-and-demo.tex](sections/07-source-and-demo.tex) |
| Hướng dẫn thực thi | [08-execution-guide.tex](sections/08-execution-guide.tex) |
| Lời cảm ơn | [09-acknowledgements.tex](sections/09-acknowledgements.tex) |

Các giai đoạn và mục chuyên sâu vẫn là cấu trúc chờ. [references.tex](references.tex) chứa 24 nguồn dạng bibliography thủ công. Năm [phụ lục](appendices/index.md) trình bày 110 AC, rubric, nghiệm thu/truy vết và biểu mẫu; không cần `.bib` hoặc công cụ bibliography riêng.

## 1. Tìm hiểu yêu cầu

- Động cơ, vấn đề, mục tiêu và phạm vi dự án.
- Giải pháp liên quan và hướng cải tiến cần kiểm chứng.
- Các bên liên quan, nhu cầu và phương pháp khai thác yêu cầu.
- Yêu cầu chức năng, phi chức năng và ca sử dụng toàn hệ thống.

Bản thảo của đề tài hiện tại: [Tìm hiểu yêu cầu](requirement-elicitation.md). Nội dung chương này được xây dựng từ tài liệu ý tưởng và lịch sử trao đổi về đề tài hiện tại.

## 2. Mô hình hóa hệ thống

- Sơ đồ hoạt động cho các luồng nghiệp vụ đã chốt.
- Sơ đồ tuần tự cho những tương tác quan trọng.
- Mô hình lớp hoặc mô hình miền phù hợp với hệ thống thực tế.

## 3. Thiết kế kiến trúc

- Mô hình dữ liệu và lược đồ quan hệ.
- Cách tổ chức kiến trúc và trách nhiệm các thành phần.
- Thiết kế giao diện, xử lý nghiệp vụ và hạ tầng phù hợp phạm vi.

## 4. Hiện thực theo giai đoạn

- Mục tiêu và phạm vi mỗi giai đoạn/sprint.
- Các luồng đã hiện thực và minh họa kết quả thực tế.
- Kiểm thử, giới hạn và phần còn lại.

## 5. Nội dung chuyên sâu

- Chỉ chọn các nội dung thực sự có trong đề tài hiện tại.
- Trình bày phương pháp, tích hợp, vận hành hoặc đánh giá khi có thiết kế và bằng chứng tương ứng.
- Không xem các mục chuyên sâu của mẫu là yêu cầu bắt buộc chọn công nghệ.

## 6. Mã nguồn và minh họa

- Địa chỉ mã nguồn của chính đề tài hiện tại khi có.
- Video hoặc kịch bản demo và dữ liệu minh họa phù hợp.

## 7. Hướng dẫn thực thi

- Điều kiện môi trường, cấu hình, cách chạy và kiểm chứng hệ thống.
- Chỉ ghi lệnh và cấu hình đã xác nhận từ mã nguồn thực tế.

## 8. Phần cuối báo cáo

- Lời cảm ơn, tài liệu tham khảo và phụ lục theo mẫu được trường/giảng viên yêu cầu.

Khung trên là điểm xuất phát từ cấu trúc mẫu. Tên chương, thứ tự và các mục học thuật bổ sung cần khớp hướng dẫn chính thức của Đồ án Chuyên ngành/Đồ án Tốt nghiệp.
