---
type: "Project Plan"
title: "Decision review tracker"
description: "What Khánh proposed and Nam settled for DEC-1 to DEC-18, and what is still open."
tags: ["planning", "backend", "contracts"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-25T02:58:35+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D35", "resource": "/docs/decisions/d35.md", "title": "Step saving and evidence types"}, {"id": "D36", "resource": "/docs/decisions/d36.md", "title": "Account access and bearer tokens"}, {"id": "D37", "resource": "/docs/decisions/d37.md", "title": "Condition-level mapping"}, {"id": "D38", "resource": "/docs/decisions/d38.md", "title": "Remaining API decisions"}, {"id": "D39", "resource": "/docs/decisions/d39.md", "title": "Nam's review"}]
---

# Theo dõi các điểm chốt

Nam đã review ngày 25/12. Bản ghi đầy đủ ở [D39](../decisions/d39.md), trạng thái từng mã ở [bảng DEC](tickets.md#quyết-định-cần-chốt). "Khuyến nghị" là của trợ lý, chưa ai duyệt.

## Còn phải chốt

Không còn điểm nào chặn ticket. Ba nhóm lựa chọn của trợ lý đã có trong code và chờ Nam, Khánh xem: DEC-19 (tách bước, đổi thứ tự, xếp ưu tiên), DEC-22 (tiêu chí cá nhân, đọc lại catalog) và DEC-23 (lịch sử, bản nháp, việc nên làm tiếp).

## Đã chốt

| Mã | Kết quả |
| --- | --- |
| DEC-1 | Theo Khánh: Bearer token trong `localStorage`, mật khẩu từ 15 ký tự, xác minh email. Link sống 15 phút, gửi lại tối đa 3 lần trong 15 phút |
| DEC-2 | Theo Khánh: mỗi đề xuất gắn một điều kiện. Đề xuất chưa duyệt được dùng với nhãn tạm thời |
| DEC-3 | Theo Khánh. UC04 đổi sang độ mới theo từng khoảng trống |
| DEC-4, DEC-5 | Đã chốt ở D35 |
| DEC-6 | Theo contract. Thêm `inUse` cho minh chứng. Chỉ bỏ qua được bước chưa bắt đầu |
| DEC-7 | Theo Khánh: giữ cả hai API |
| DEC-8 | Giữ `observed_unmet`, AI trả thêm `unmet` kèm trích dẫn |
| DEC-9 | Tài khoản Google cho demo, gửi qua SMTP cổng 587 |
| DEC-10 | Rà soát không đổi trạng thái bước. Bỏ `continue`, thêm sự kiện `goal_change` và `dispute`. Bản nháp lưu trên máy chủ: mỗi bước một nháp kết quả, mỗi mục tiêu một nháp tổng kết (Nam chốt 29/12) |
| DEC-11 | Theo Khánh, ẩn thêm mốc đã được rà soát. Chuông xem lùi 30 ngày |
| DEC-12 | Theo Khánh. Biên nhận 7 ngày, dấu xóa có bản ở database riêng |
| DEC-16 | Mọi contract có `422` đều khai báo `errors` |
| DEC-14 | Chỉ xếp khoảng trống, mục đầu là ưu tiên hiện tại |
| DEC-15 | Có API sửa tên: `PATCH /accounts/current`. Khánh dùng hay không tùy UI |
| DEC-13 | Khánh rà soát và công bố năm tiêu chí ở [RP18](../../report/research/rp18-catalog-criteria.md). Nam chốt 28/12 |
| DEC-17 | DeepSeek V4.1 Flash trên AMD Token Lab cho buổi bảo vệ, dự phòng Gemini Helium. Nam chốt 28/12 |
| DEC-18 | App chạy trên máy Oracle A1, PostgreSQL ở Neon Free ([D40](../decisions/d40.md)) |

## Việc báo cho Khánh

- [x] Sinh lại client (tự sinh mỗi lần cài frontend), vì D39 đổi contract của UC00, UC02, UC03, UC04, UC06 và UC08a, và thêm `errors` vào 8 contract.
- [ ] Nam nhận luôn worker và AI giả lập (KH-01), Khánh không cần làm phần này.
- [ ] Sửa các màn trong [PENDING](../../contracts/PENDING.md).
- [ ] Biết model đã đổi (DEC-17) và phần gọi Gemini nay nằm ở `GeminiModel`, dùng chung cho nhận định và đối chiếu.
- [ ] Làm màn gợi ý bước (D18.07, D35.07) theo [contract](../../contracts/uc05-progress/README.md#suggested-steps), và bỏ câu mẫu đang cho sẵn đáp án ở trang kế hoạch (DEC-21).
- [ ] Ghi trên màn nộp minh chứng rằng nội dung được gửi cho dịch vụ AI bên ngoài.
- [x] Làm màn đăng ký, xác minh và đăng nhập. Link trong thư mở `/verify-email#id=…&token=…`, màn này hỏi lại mật khẩu rồi gọi `POST /email-verifications/{id}/confirm`.
- [x] Làm màn quên mật khẩu và đặt lại mật khẩu. Link trong thư mở `/reset-password#id=…&token=…`, rồi gọi `POST /recoveries/{id}/confirm`.
- [x] Bật `VITE_ENABLE_ASSESSMENTS` và `VITE_ENABLE_PLANNING` cho bản web thật. Chưa bật mapping.
- [ ] Rà soát và công bố bốn tiêu chí còn lại bằng `python catalog/publish.py`. SWE-TST-01 bản 1.0 đã công bố.
- [ ] Bật `VITE_ENABLE_PERSONAL_CRITERIA`: màn hiện có chạy được với backend. Thay ô nhập ID bằng danh sách `GET /personal-criteria?state=active`, thêm nút lưu trữ (DEC-22).
- [ ] Bật `VITE_ENABLE_REVIEWS`: màn tổng kết hiện có gọi đúng ba API đã xong. Thêm tự lưu nháp (DEC-23).
- [ ] Thay mã dài (ID) bằng tên ở phần đánh giá và khoảng trống của trang Minh chứng.
- [ ] Bật `VITE_ENABLE_OPERATOR` nếu muốn dùng màn quản trị. BE-31, BE-32, BE-33 đã có; thêm danh sách bản nháp và lịch sử, bỏ câu nhắc không tìm lại được bản nháp.
- [ ] Biết app chuyển từ Render sang Oracle. Báo cáo đang mô tả Render Free, cần quyết định có sửa không.
