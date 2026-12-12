---
type: "Report Reference Guide"
title: "Đối chiếu cấu trúc báo cáo mẫu"
description: "Cấu trúc, độ chi tiết và giới hạn sử dụng báo cáo mẫu do người dùng cung cấp."
tags: ["report", "structure"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T08:51:26Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"id": "EXAMPLE01", "resource": "/report/sources/examples/sample-capstone-report.pdf", "title": "User-supplied specialized project report, structure reference only"}]
---

# Đối chiếu cấu trúc báo cáo mẫu

Nguồn: [bản PDF nguyên trạng](sample-capstone-report.pdf), tên gốc `HK252-DAGD1-108_2252141_2252518_2252625 (1).pdf`, do người dùng cung cấp ngày 06/12/2026 từ `D:/Downloads_D_Directory/`. Tên trên bìa: *Designing and Implementing of Multimedia Learning Website*. Có **152 trang PDF**, gồm bìa và 151 trang được đánh số. SHA-256: `F0AB4190872D1375F6F3E84131B70AC849CA6F3AE748766107F537B8788F865C`.

Đã đọc mục lục (trang PDF 5–9), danh mục hình, và các trang đại diện về FR, use case, kiến trúc, dữ liệu, thuật toán, lựa chọn công nghệ, kiểm thử, kết luận và tài liệu tham khảo. Đã xem hình render trang PDF 5, 36 và 75. Đây là đối chiếu cấu trúc, không phải kiểm chứng toàn bộ tính đúng của 152 trang hoặc xác nhận mẫu trường bắt buộc.

## Bản đồ mẫu và cách áp dụng

Số trang trong cột dưới là trang vật lý của PDF, không phải số in ở chân trang.

| Phần mẫu | Vị trí | Điều cần học | Áp dụng cho đề tài SWE |
| --- | --- | --- | --- |
| Bìa, lời mở đầu/abstract, mục lục, danh mục, viết tắt | PDF 1–15; mục lục PDF 5–9 | Một báo cáo được đọc như tài liệu hoàn chỉnh | Giữ bìa hiện tại; thêm phần tóm tắt/danh mục phù hợp mẫu chính thức; không lấy tên/MSSV của mẫu |
| 1. Introduction | Bắt đầu PDF 16, số in 15 | Context → existing systems → problem → objectives → scope → thesis structure | Viết bài toán và phạm vi sản phẩm hoàn chỉnh, không gọi báo cáo là bản demo |
| 2. System Analysis | Bắt đầu PDF 19, số in 18 | Stakeholders/actors; FR nhóm theo nghiệp vụ; NFR; sơ đồ và bảng UC; sequence/activity/class | Cần đủ nghiệp vụ đã chọn và đường đi ngoại lệ quan trọng, không chỉ một ví dụ gọi AI |
| Bảng UC | Ví dụ PDF 36, số in 35 | Tên, actor, mô tả, tiền/hậu điều kiện, luồng chính, thay thế và exception | Dùng cùng độ rõ cho quản lý minh chứng, phân tích/rà soát, lập kế hoạch và review; không chép quy trình Google OAuth |
| 3. System Design | Bắt đầu PDF 72, số in 71 | Lý do kiến trúc, hình tổng thể, entity/attribute/relationship/index, thuật toán, UI | Liên kết từng thiết kế với FR/NFR; cần hợp đồng inference, dữ liệu suy ra và giao diện ngoài schema lưu trữ |
| Kiến trúc và dữ liệu | PDF 75–77 | Sơ đồ có giải thích trách nhiệm; bảng dữ liệu có ý nghĩa | Không mặc định microservice, queue, cache hoặc database chỉ vì mẫu có |
| Thuật toán | Bắt đầu PDF 92, số in 91 | Đầu vào, ký hiệu, quy tắc và bước xử lý có thể truy vết | Giải thích cách đối sánh/đánh giá/gợi ý hành động của mình; không áp dụng W-HKT/FSRS của IELTS nếu không có lý do |
| UI | Bắt đầu PDF 97, số in 96 | User flow và từng màn hình theo task | Wireframe, nội dung hiển thị, trạng thái rỗng/chờ/lỗi/cũ, thao tác chỉnh sửa nhận định |
| 4. Technology choices | Bắt đầu PDF 111, số in 110 | Nêu nhu cầu trước khi so sánh lựa chọn | Chỉ so sánh ứng viên liên quan; nguồn chính thức và điều kiện đo hỗ trợ quyết định; không chép các khẳng định hiệu năng từ mẫu |
| 5. Implementations | Bắt đầu PDF 127, số in 126 | Hiện thực theo module, API và minh họa; mục testing plan ở PDF 142 | Lập kế hoạch trước; chỉ viết đã làm khi có bằng chứng. Tách chương kiểm thử/triển khai để kết quả không bị lẫn kế hoạch |
| 6. Conclusion | Bắt đầu PDF 145, số in 144 | Phân biệt phần đã hoàn thành, giới hạn và kế hoạch tiếp | Chỉ kết luận sau khi có kết quả; sprint không thu nhỏ phạm vi báo cáo |
| References | PDF 149–152 | Nguồn gắn với nhận định cụ thể | Không nhập bibliography của mẫu; mỗi nguồn phải thực sự đọc và hỗ trợ claim đang viết |

## Điều không kế thừa

- Nghiệp vụ IELTS, taxonomy bài tập, điểm band, timer, streak, quyền admin xem toàn bộ người học.
- Stack, database, dịch vụ cloud, provider AI, công thức hoặc các giá trị trọng số của nhóm khác.
- Số liệu, hình UI, kiến trúc, kết quả test, nhân sự hoặc tuyên bố đã triển khai.
- Độ dài 152 trang như một chỉ tiêu. Đủ yêu cầu và lập luận quan trọng là tiêu chí, không phải đủ số trang.
- Tính bắt buộc của một chuẩn học thuật: bản mẫu cũng là sản phẩm của một nhóm, không thay hướng dẫn chính thức của học phần.

## Cấu trúc dùng cho báo cáo của mình

Giữ mạch của mẫu và tách phần cuối cho dễ kiểm chứng: **1 Giới thiệu; 2 Phân tích hệ thống; 3 Thiết kế hệ thống; 4 Lựa chọn công nghệ và quyết định; 5 Hiện thực; 6 Kiểm thử và đánh giá; 7 Triển khai và vận hành; 8 Kết luận**. Hai chương 6–7 tách từ nhóm nội dung implementation/testing của mẫu; không thêm nghĩa vụ dùng hạ tầng phức tạp.

PDF mẫu là tài liệu đối chiếu nội bộ, **không đưa vào bibliography như bằng chứng học thuật cho tính đúng của kiến trúc hay năng lực sinh viên**. Xem [execution plan](../../execution-plan.md) để thực hiện theo từng phần.
