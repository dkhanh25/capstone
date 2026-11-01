---
type: "Report Guide"
title: "Tài liệu báo cáo đồ án"
description: "Tài liệu báo cáo đồ án."
tags: ["README.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T10:12:12Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "TEX1", "resource": "/report/main.tex", "title": "LaTeX report source populated on 2026-11-01"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "Current user documentation instructions"}]
---

# Tài liệu báo cáo đồ án

Cập nhật ngày 01/11/2026. Hướng hiện tại là **nền tảng hỗ trợ phát triển năng lực Software Engineering cá nhân hóa — Option C**. Bản LaTeX đã có chương yêu cầu và phụ lục theo baseline 1.0, với Backend là role MVP. Các phần kiến trúc/hiện thực vẫn là cấu trúc chờ.

## Bắt đầu từ đâu

- [Bản thảo tìm hiểu yêu cầu](requirement-elicitation.md): nội dung tiếng Việt để tiếp tục hoàn thiện chương Requirement elicitation.
- [Ma trận truy vết yêu cầu](requirement-traceability.md): nối nguồn, nhu cầu, chức năng, ca sử dụng và cách kiểm chứng.
- [Kế hoạch và biểu mẫu nghiên cứu](research/ke-hoach-va-bieu-mau.md): phỏng vấn, ghi chép, kiểm thử ý tưởng và tổng hợp phát hiện.
- [Bằng chứng từ lịch sử trò chuyện](sources/chat-evidence.md): quyết định chọn C và bối cảnh thay đổi đề tài.
- [Danh mục nguồn dự án](sources/source-inventory.md): đường dẫn, kích thước và mã kiểm tra hai tài liệu Word liên quan.
- [Bản trích kick-off](sources/kick-off-extracted.md) và [bản trích ideation](sources/ideation-extracted.md): nội dung có nhãn đoạn để tra cứu; DOCX gốc được giữ tại `sources/originals/`.
- [Kho tri thức triển khai bằng tiếng Anh](../docs/README.md).

## Trạng thái bản thảo

Bản đặc tả làm việc đã chốt phạm vi, rubric và ngưỡng nghiệm thu tại [baseline 1.0](../docs/requirements/baseline-v1.md). Việc này khác với phê duyệt nội dung bởi con người, nghiên cứu người dùng hoàn tất hoặc ứng dụng đã qua kiểm thử. Các giả thuyết và ngưỡng chưa được báo cáo như kết quả đo.

Quy ước: **đã xác nhận** là phát biểu trực tiếp của người dùng; **đề xuất** là phương án từ tài liệu ý tưởng hoặc lần tổng hợp này; **giả thuyết** cần nghiên cứu; **chưa có bằng chứng** không đồng nghĩa với chưa từng xảy ra bên ngoài các nguồn truy cập được.

## Khung LaTeX và cách tiếp tục viết

[main.tex](main.tex) là tệp chính, nạp năm phần nội dung của chương yêu cầu, 24 tài liệu tham khảo và năm [phụ lục](appendices/index.md). Có bảng nhiều trang, mã AC có tham chiếu và sơ đồ ca sử dụng TikZ không cần ảnh xuất ngoài. Nội dung dự án cũ không được khôi phục; chỉ dùng logo trường như tài sản chung.

[sections/01-requirement-elicitation.tex](sections/01-requirement-elicitation.tex) nạp các tệp `01a`–`01e`; các chương 02–09 giữ cấu trúc ban đầu. Chi tiết đủ 110 AC nằm trong phụ lục FR/NFR, gồm 101 AC MVP và chín AC để sau. Định dạng chung ở [formatting.tex](formatting.tex).

Để thử compile: chọn `report/main.tex` làm main document và biên dịch với thư mục làm việc `report/`, hoặc upload nguyên thư mục `report/` và chọn `main.tex`. Có nhánh font cho pdfLaTeX (T5/vntex) và XeLaTeX/LuaLaTeX (TeX Gyre); các gói cần dùng được khai báo trong main/formatting. Chạy ít nhất hai lượt hoặc chế độ build tự động để cập nhật mục lục, số trang và tham chiếu. Danh mục nguồn dùng `thebibliography`, không cần BibTeX/Biber.

Bìa còn các ô chờ học phần, giảng viên, MSSV, lớp và thời điểm nộp vì chưa có xác nhận hiện tại. Tên đề tài trên bìa được ghi rõ là tên làm việc. Mẫu chính thức và thông tin bìa cần đối chiếu trước khi nộp.

Kiểm tra cấu trúc xác nhận đủ 110 mã AC duy nhất, 24 nguồn, không thiếu citation/ref và không trùng label trực tiếp. Compiler tích hợp của ứng dụng không khởi động được (`Access is denied`, không tìm thấy TeX Live), nên chưa xác nhận compile thành công hoặc kiểm tra PDF bằng mắt. Không có PDF được công bố là đã render.

Tài liệu báo cáo dùng tiếng Việt; tên công nghệ và thuật ngữ chuyên ngành có thể giữ tiếng Anh khi giúp diễn đạt chính xác. Kiến thức kỹ thuật, hợp đồng dữ liệu và tài liệu triển khai chi tiết được duy trì trong `docs/` để hạn chế đọc lặp lại tài liệu gốc.
